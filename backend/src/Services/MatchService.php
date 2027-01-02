<?php

namespace App\Services;

use App\Entity\Joueur;
use App\Entity\Equipe;
use App\Entity\MatchEquipe;
use App\Services\JoueurService;
use App\Services\EquipeService;
use Symfony\Component\HttpKernel\Exception\NotFoundHttpException;
use Symfony\Component\HttpKernel\Exception\UnprocessableEntityHttpException;
use Doctrine\ORM\EntityManagerInterface;

final class MatchService
{
    public function __construct(
        private JoueurService $joueurService,
        private EquipeService $equipeService,
        private EntityManagerInterface $entityManager
    ) {}

    public function JouerMatch(?Equipe $equipe1, ?Equipe $equipe2): MatchEquipe {

        if ($equipe1 === null || $equipe2 === null) {
            throw new NotFoundHttpException("Une des équipes choisies est introuvable.");
        }

        if ($equipe1 === $equipe2) {
            throw new UnprocessableEntityHttpException("Impossible de jouer : choisissez deux équipes différentes.");
        }
        if ($equipe1->titulaires()->isEmpty() || $equipe2->titulaires()->isEmpty()) {
            throw new UnprocessableEntityHttpException("Impossible de jouer : chaque équipe doit avoir un titulaire.");
        }

        if ($this->joueurService->verifierJoueurBlesse($equipe1) || $this->joueurService->verifierJoueurBlesse($equipe2)) {
            throw new UnprocessableEntityHttpException("Impossible de jouer : un joueur est blessé");
        }

        if ($this->joueurService->verifierJoueurSansPoste($equipe1) || $this->joueurService->verifierJoueurSansPoste($equipe2)) {
            throw new UnprocessableEntityHttpException("Impossible de jouer : un joueur n'a pas de poste");
        }

        $puissanceEquipe1 = $this->CalculerRangEquipe($equipe1);
        $puissanceEquipe2 = $this->CalculerRangEquipe($equipe2);
        $scoreEquipe1 = $this->GenererScore($this->CalculerButsAttendus($puissanceEquipe1));
        $scoreEquipe2 = $this->GenererScore($this->CalculerButsAttendus($puissanceEquipe2));

        // enregistrement du match actuel
        $match = (new MatchEquipe())
            ->setDateMatch(new \DateTime())
            ->setDateCreation(new \DateTime())
            ->setScoreDomicile($scoreEquipe1)
            ->setScoreExterieur($scoreEquipe2)
            ->setEquipeDomicile($equipe1)
            ->setEquipeExterieure($equipe2);

        if ($scoreEquipe1 > $scoreEquipe2) {
            $resultatEquipe1 = 'victoire';
            $resultatEquipe2 = 'defaite';
            $this->mettreAJourStatistiquesEquipe($equipe1, $resultatEquipe1);
            $this->mettreAJourStatistiquesEquipe($equipe2, $resultatEquipe2);

        } elseif ($scoreEquipe1 < $scoreEquipe2) {
            $resultatEquipe1 = 'defaite';
            $resultatEquipe2 = 'victoire';
            $this->mettreAJourStatistiquesEquipe($equipe1, $resultatEquipe1);
            $this->mettreAJourStatistiquesEquipe($equipe2, $resultatEquipe2);

        } else {
            $resultatEquipe1 = 'egalite';
            $resultatEquipe2 = 'egalite';
            $this->mettreAJourStatistiquesEquipe($equipe1, $resultatEquipe1);
            $this->mettreAJourStatistiquesEquipe($equipe2, $resultatEquipe2);
        }

        $this->joueurService->attribuerPointsStats($equipe1, $resultatEquipe1);
        $this->joueurService->attribuerPointsStats($equipe2, $resultatEquipe2);
        $this->joueurService->diminuerAbsence();
        $this->equipeService->verifierBlessures($equipe1);
        $this->equipeService->verifierBlessures($equipe2);

        // envoi en BDD
        $this->entityManager->persist($match);
        $this->entityManager->flush();

        return $match;

    }


    public function mettreAJourStatistiquesEquipe(Equipe $equipe, string $resultat): void {

        $equipe->setNbMatchs($equipe->getNbMatchs() + 1);

        if ($resultat === 'victoire') {
            $equipe->setNbVictoires($equipe->getNbVictoires() + 1);
            $equipe->setNiveauGlobal(clamp($equipe->getNiveauGlobal() +  random_int(1, 5), 0, 100));
        } elseif ($resultat === 'defaite') {
            $equipe->setNbDefaites($equipe->getNbDefaites() + 1);
            $equipe->setNiveauGlobal(clamp($equipe->getNiveauGlobal() -  random_int(1, 5), 0, 100));
        }

        $this->entityManager->flush();
    }

    // détermine le rang de chaque joueur en fonction de ses statistiques actuelles
    public function CalculerRangJoueur(Joueur $joueur): float
    {
        return ($joueur->getForce() ?? 0) * 0.25
            + ($joueur->getVitesse() ?? 0) * 0.25
            + ($joueur->getTechnique() ?? 0) * 0.30
            + ($joueur->getEndurance() ?? 0) * 0.20;
    }

    // détermine le rang de l'équipe en fonction des statistiques de ses joueurs
    public function CalculerRangEquipe(Equipe $equipe): float
    {
        $joueurs = $equipe->titulaires();

        if ($joueurs->isEmpty()) {
            return 0.0;
        }

        $sommeNotes = 0.0;
        foreach ($joueurs as $joueur) {
            $sommeNotes += $this->CalculerRangJoueur($joueur);
        }

        return max(0.0, min(100.0, $sommeNotes / $joueurs->count()));
    }

    // prévision du nombre de buts attendue en fonction du rang de chaque equipe
    public function CalculerButsAttendus(float $puissanceEquipe): float
    {
        $puissanceEquipe = max(0.0, min(100.0, $puissanceEquipe));

        return 1 + 3 * ($puissanceEquipe / 100);
    }

    public function GenererScore(float $butsAttendus): int
    {
        // Algorithme de Knuth pour tirer un entier suivant une loi de Poisson.
        // La loi de Poisson permet de générer un nombre aléatoire d'événements (buts) à partir d'une moyenne attendue.
        $seuil = exp(-max(0.0, $butsAttendus));
        $produit = 1.0;
        $buts = 0;

        do {
            $buts++;
            $produit *= random_int(1, 1_000_000) / 1_000_000;
        } while ($produit > $seuil);

        return $buts - 1;
    }
}
