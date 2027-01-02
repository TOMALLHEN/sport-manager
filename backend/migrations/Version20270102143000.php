<?php

declare(strict_types=1);

namespace DoctrineMigrations;

use Doctrine\DBAL\Schema\Schema;
use Doctrine\Migrations\AbstractMigration;

final class Version20270102143000 extends AbstractMigration
{
    public function getDescription(): string
    {
        return 'Distinguer les titulaires des remplaçants sans modifier les affectations';
    }

    public function up(Schema $schema): void
    {
        $this->addSql('ALTER TABLE joueur ADD titulaire BOOLEAN DEFAULT TRUE NOT NULL');
    }

    public function down(Schema $schema): void
    {
        $this->addSql('ALTER TABLE joueur DROP COLUMN titulaire');
    }
}
