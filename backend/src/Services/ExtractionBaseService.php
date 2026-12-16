<?php

namespace App\Services;

use Doctrine\DBAL\Connection;
use RuntimeException;

/**
 * Exporte les tables de la base de données dans un fichier CSV par table.
 */
final class ExtractionBaseService
{
    public function __construct(private readonly Connection $connection)
    {
    }

    /**
     * Exporte toutes les tables dans le répertoire indiqué.
     *
     * encodage UTF-8, séparateur point-virgule et
     * première ligne avec les noms des colonnes.
     *
     * @return list<string> Chemins absolus des fichiers créés
     */
    public function extraireVersCsv(string $repertoire): array
    {
        if (!is_dir($repertoire) && !mkdir($repertoire, 0775, true) && !is_dir($repertoire)) {
            throw new RuntimeException(sprintf('Impossible de créer le répertoire « %s ».', $repertoire));
        }

        $repertoire = rtrim($repertoire, DIRECTORY_SEPARATOR);
        $schemaManager = $this->connection->createSchemaManager();
        $fichiers = [];

        foreach ($schemaManager->listTableNames() as $nomTable) {
            $chemin = $repertoire . DIRECTORY_SEPARATOR . $nomTable . '.csv';
            $flux = fopen($chemin, 'wb');

            if ($flux === false) {
                throw new RuntimeException(sprintf('Impossible de créer le fichier CSV « %s ».', $chemin));
            }

            try {
                // BOM UTF-8 pour une ouverture correcte dans les tableurs courants.
                if (fwrite($flux, "\xEF\xBB\xBF") === false) {
                    throw new RuntimeException(sprintf('Impossible d’écrire dans le fichier « %s ».', $chemin));
                }

                $colonnes = array_keys($schemaManager->listTableColumns($nomTable));
                $this->ecrireLigne($flux, $colonnes, $chemin);

                $requete = sprintf(
                    'SELECT * FROM %s',
                    $this->connection->getDatabasePlatform()->quoteIdentifier($nomTable),
                );

                foreach ($this->connection->executeQuery($requete)->iterateAssociative() as $ligne) {
                    $this->ecrireLigne($flux, array_values($ligne), $chemin);
                }
            } finally {
                fclose($flux);
            }

            $fichiers[] = $chemin;
        }

        return $fichiers;
    }

    /** @param resource $flux @param list<mixed> $valeurs */
    private function ecrireLigne($flux, array $valeurs, string $chemin): void
    {
        if (fputcsv($flux, $valeurs, ';', '"', '', "\r\n") === false) {
            throw new RuntimeException(sprintf('Impossible d’écrire dans le fichier « %s ».', $chemin));
        }
    }
}
