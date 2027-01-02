<?php

namespace App\Services;

use Doctrine\DBAL\Connection;
use Doctrine\DBAL\Exception\ForeignKeyConstraintViolationException;
use RuntimeException;
use Throwable;

final class ImportationBaseService
{
    public function __construct(private readonly Connection $connection)
    {
    }

    // Importe un ou plusieurs CSV exportés et conserve leurs identifiants.
    public function importerDepuisFichiers(array $fichiers): array
    {
        if ($fichiers === []) {
            throw new RuntimeException('Sélectionnez au moins un fichier CSV à importer.');
        }

        $schema = $this->connection->createSchemaManager();
        $tablesDisponibles = $schema->listTableNames();
        $imports = [];

        foreach ($fichiers as $fichier) {
            if (!is_file($fichier) || strtolower(pathinfo($fichier, PATHINFO_EXTENSION)) !== 'csv') {
                throw new RuntimeException(sprintf('Le fichier « %s » est introuvable ou n’est pas un CSV.', basename($fichier)));
            }

            $table = pathinfo($fichier, PATHINFO_FILENAME);
            if (!in_array($table, $tablesDisponibles, true)) {
                throw new RuntimeException(sprintf('Aucune table ne correspond au fichier « %s.csv ».', $table));
            }
            if (isset($imports[$table])) {
                throw new RuntimeException(sprintf('Plusieurs fichiers ciblent la table « %s ».', $table));
            }

            $colonnes = $schema->listTableColumns($table);
            $imports[$table] = [
                'file' => $fichier,
                'columns' => $colonnes,
                'rows' => $this->lireCsv($fichier, array_keys($colonnes)),
            ];
        }

        $clesEtrangeres = [];
        foreach (array_keys($imports) as $table) {
            $clesEtrangeres[$table] = $schema->listTableForeignKeys($table);
        }
        $ordre = $this->ordonnerSelonClesEtrangeres(array_keys($imports), $clesEtrangeres);
        $compteurs = [];

        $this->connection->beginTransaction();
        try {
            foreach ($ordre as $table) {
                $colonnes = $imports[$table]['columns'];
                $colonnesLigne = array_keys($colonnes);
                $placeholders = implode(', ', array_fill(0, count($colonnesLigne), '?'));
                $colonnesSql = implode(', ', array_map(
                    fn (string $colonne): string => $this->connection->quoteIdentifier($colonne),
                    $colonnesLigne,
                ));
                $sql = sprintf(
                    'INSERT INTO %s (%s) VALUES (%s)',
                    $this->connection->quoteIdentifier($table),
                    $colonnesSql,
                    $placeholders,
                );

                foreach ($imports[$table]['rows'] as $numeroLigne => $ligne) {
                    $valeurs = [];
                    foreach ($colonnesLigne as $colonne) {
                        $valeurs[] = $this->convertirValeur($ligne[$colonne], $colonnes[$colonne]->getTypeName(), $colonnes[$colonne]->getNotnull());
                    }

                    try {
                        $this->connection->executeStatement($sql, $valeurs);
                    } catch (Throwable $exception) {
                        throw new RuntimeException(sprintf(
                            'Erreur dans %s.csv, ligne %d : %s',
                            $table,
                            $numeroLigne + 2,
                            $exception instanceof ForeignKeyConstraintViolationException
                                ? 'une référence vers une autre table est absente.'
                                : $exception->getMessage(),
                        ), 0, $exception);
                    }
                }

                $compteurs[$table] = count($imports[$table]['rows']);
                $this->recalerSequence($table, $colonnes);
            }

            $this->connection->commit();
        } catch (Throwable $exception) {
            if ($this->connection->isTransactionActive()) {
                $this->connection->rollBack();
            }

            throw $exception;
        }

        return $compteurs;
    }

    // Lit un CSV et vérifie que ses en-têtes correspondent aux colonnes attendues.
    private function lireCsv(string $fichier, array $colonnesAttendues): array
    {
        $flux = fopen($fichier, 'rb');
        if ($flux === false) {
            throw new RuntimeException(sprintf('Impossible de lire « %s ».', basename($fichier)));
        }

        try {
            $entetes = fgetcsv($flux, null, ';', '"', '');
            if ($entetes === false) {
                throw new RuntimeException(sprintf('Le fichier « %s » est vide.', basename($fichier)));
            }
            $entetes[0] = preg_replace('/^\xEF\xBB\xBF/', '', (string) $entetes[0]);
            if ($entetes !== $colonnesAttendues) {
                throw new RuntimeException(sprintf(
                    'Les colonnes de « %s » ne correspondent pas à la table. Colonnes attendues : %s.',
                    basename($fichier),
                    implode(', ', $colonnesAttendues),
                ));
            }

            $lignes = [];
            while (($valeurs = fgetcsv($flux, null, ';', '"', '')) !== false) {
                if ($valeurs === [null] || (count($valeurs) === 1 && $valeurs[0] === null)) {
                    continue;
                }
                if (count($valeurs) !== count($entetes)) {
                    throw new RuntimeException(sprintf('Nombre de colonnes invalide dans « %s », ligne %d.', basename($fichier), count($lignes) + 2));
                }

                $lignes[] = array_combine($entetes, array_map(
                    static fn (mixed $valeur): ?string => $valeur === null ? null : (string) $valeur,
                    $valeurs,
                ));
            }

            return $lignes;
        } finally {
            fclose($flux);
        }
    }

    // Trie les tables selon leurs dépendances de clés étrangères.
    private function ordonnerSelonClesEtrangeres(array $tables, array $cles): array
    {
        $ordre = [];
        $enAttente = $tables;

        while ($enAttente !== []) {
            $progression = false;
            foreach ($enAttente as $table) {
                $dependances = [];
                foreach ($cles[$table] ?? [] as $cle) {
                    $cible = $cle->getForeignTableName();
                    if ($cible !== $table && in_array($cible, $tables, true)) {
                        $dependances[] = $cible;
                    }
                }
                if (array_diff($dependances, $ordre) !== []) {
                    continue;
                }

                $ordre[] = $table;
                $enAttente = array_values(array_diff($enAttente, [$table]));
                $progression = true;
            }

            if (!$progression) {
                throw new RuntimeException('Les fichiers sélectionnés contiennent des dépendances circulaires entre tables.');
            }
        }

        return $ordre;
    }

    private function convertirValeur(?string $valeur, string $type, bool $obligatoire): mixed
    {
        if ($valeur === null || $valeur === '') {
            return $obligatoire ? ($type === 'string' || $type === 'text' ? '' : null) : null;
        }

        return match ($type) {
            'boolean' => match (strtolower($valeur)) {
                '1', 'true', 't', 'yes', 'on' => true,
                '0', 'false', 'f', 'no', 'off' => false,
                default => throw new RuntimeException(sprintf('Valeur booléenne invalide : « %s ».', $valeur)),
            },
            'integer', 'smallint', 'bigint' => filter_var($valeur, FILTER_VALIDATE_INT) !== false
                ? (int) $valeur
                : throw new RuntimeException(sprintf('Valeur entière invalide : « %s ».', $valeur)),
            default => $valeur,
        };
    }

    // Aligne la séquence PostgreSQL sur le plus grand identifiant importé.
    private function recalerSequence(string $table, array $colonnes): void
    {
        if (!isset($colonnes['id']) || !$this->connection->getDatabasePlatform() instanceof \Doctrine\DBAL\Platforms\PostgreSQLPlatform) {
            return;
        }

        $tableSql = $this->connection->quoteIdentifier($table);
        $idSql = $this->connection->quoteIdentifier('id');
        $this->connection->executeStatement(
            "SELECT setval(pg_get_serial_sequence(:table, 'id'), COALESCE((SELECT MAX($idSql) FROM $tableSql), 1), EXISTS (SELECT 1 FROM $tableSql))",
            ['table' => $table],
        );
    }
}
