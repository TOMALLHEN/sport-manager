<?php

declare(strict_types=1);

namespace App\Controller;

use App\Repository\EquipeRepository;
use Doctrine\ORM\EntityManagerInterface;
use Symfony\Component\HttpFoundation\JsonResponse;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\Routing\Attribute\Route;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;

final class CompositionController extends AbstractController
{
    #[Route('/api/equipes/{id}/composition', name: 'enregistrer_composition', requirements: ['id' => '\d+'], methods: ['PUT'])]
    public function enregistrer(int $id, Request $requete, EquipeRepository $equipes, EntityManagerInterface $gestionnaire): JsonResponse
    {
        $equipe = $equipes->find($id);
        if (!$equipe) {
            return $this->json(['message' => 'Équipe introuvable.'], 404);
        }

        $ids = $requete->toArray()['titulaires'] ?? null;
        if (!is_array($ids) || !array_is_list($ids) || !$ids) {
            return $this->json(['message' => 'Sélectionnez au moins un titulaire.'], 422);
        }

        $effectif = [];
        foreach ($equipe->getJoueurs() as $joueur) {
            $effectif[$joueur->getId()] = $joueur;
        }

        // Valider toute la sélection avant de modifier le moindre joueur.
        $selection = [];
        foreach ($ids as $numero) {
            if (!is_int($numero) || !isset($effectif[$numero]) || isset($selection[$numero])) {
                return $this->json(['message' => 'Joueur en double ou absent de cette équipe.'], 422);
            }
            $joueur = $effectif[$numero];
            if ($joueur->isBlesse() || null === $joueur->getPoste()) {
                return $this->json(['message' => 'Chaque titulaire doit être disponible et avoir un poste.'], 422);
            }
            $selection[$numero] = true;
        }

        foreach ($effectif as $numero => $joueur) {
            $joueur->setTitulaire(isset($selection[$numero]));
        }
        $gestionnaire->flush();

        return $this->json(['titulaires' => $ids]);
    }
}
