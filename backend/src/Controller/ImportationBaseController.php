<?php

namespace App\Controller;

use App\Services\ImportationBaseService;
use RuntimeException;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\JsonResponse;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\Routing\Attribute\Route;
use Symfony\Component\HttpFoundation\File\UploadedFile;

final class ImportationBaseController extends AbstractController
{
    #[Route(
        '/api/importer-base',
        name: 'importer_base',
        methods: ['POST']
    )]
    public function importer(Request $request, ImportationBaseService $importationBaseService): JsonResponse
    {
        $fichiers = $request->files->all('fichiers');
        if ($fichiers === []) {
            return $this->json(['erreur' => 'Sélectionnez au moins un fichier CSV dans le champ « fichiers ».'], 400);
        }

        $chemins = [];
        foreach ($fichiers as $fichier) {
            if (!$fichier instanceof UploadedFile || !$fichier->isValid()) {
                return $this->json(['erreur' => 'Un fichier n’a pas été téléversé correctement.'], 400);
            }
            if (strtolower($fichier->getClientOriginalExtension()) !== 'csv') {
                return $this->json(['erreur' => 'Seuls les fichiers CSV sont acceptés.'], 400);
            }

            $chemins[] = $fichier->getPathname();
        }

        try {
            $resultat = $importationBaseService->importerDepuisFichiers($chemins);
        } catch (RuntimeException $exception) {
            return $this->json(['erreur' => $exception->getMessage()], 400);
        }

        return $this->json([
            'message' => 'Import terminé.',
            'lignes_importees' => $resultat,
            'total' => array_sum($resultat),
        ]);
    }
}
