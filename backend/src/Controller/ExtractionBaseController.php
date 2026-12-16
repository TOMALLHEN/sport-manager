<?php

namespace App\Controller;

use App\Services\ExtractionBaseService;
use RuntimeException;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\BinaryFileResponse;
use Symfony\Component\HttpFoundation\ResponseHeaderBag;
use Symfony\Component\Routing\Attribute\Route;

final class ExtractionBaseController extends AbstractController
{
    #[Route(
        '/api/exporter-base',
        name: 'exporter_base',
        methods: ['GET']
    )]
    public function exporter(ExtractionBaseService $extractionBaseService): BinaryFileResponse
    {
        $repertoire = sys_get_temp_dir() . DIRECTORY_SEPARATOR . 'export_base_' . bin2hex(random_bytes(8));
        $archive = $repertoire . '.zip';

        if (!mkdir($repertoire, 0775, true)) {
            throw new RuntimeException('Impossible de préparer l’export de la base.');
        }

        try {
            $fichiersCsv = $extractionBaseService->extraireVersCsv($repertoire);
            $zip = new \ZipArchive();

            if ($zip->open($archive, \ZipArchive::CREATE | \ZipArchive::OVERWRITE) !== true) {
                throw new RuntimeException('Impossible de créer l’archive ZIP de la base.');
            }

            try {
                foreach ($fichiersCsv as $fichierCsv) {
                    if (!$zip->addFile($fichierCsv, basename($fichierCsv))) {
                        throw new RuntimeException(sprintf('Impossible d’ajouter « %s » à l’archive.', basename($fichierCsv)));
                    }
                }
            } finally {
                $zip->close();
            }
        } catch (\Throwable $exception) {
            foreach (glob($repertoire . DIRECTORY_SEPARATOR . '*') ?: [] as $fichier) {
                if (is_file($fichier)) {
                    unlink($fichier);
                }
            }
            rmdir($repertoire);
            if (is_file($archive)) {
                unlink($archive);
            }

            throw $exception;
        }

        foreach (glob($repertoire . DIRECTORY_SEPARATOR . '*') ?: [] as $fichier) {
            if (is_file($fichier)) {
                unlink($fichier);
            }
        }
        rmdir($repertoire);

        $response = new BinaryFileResponse($archive);
        $response->setContentDisposition(
            ResponseHeaderBag::DISPOSITION_ATTACHMENT,
            'export-base-' . date('Y-m-d_H-i-s') . '.zip',
        );
        $response->headers->set('Content-Type', 'application/zip');
        $response->deleteFileAfterSend(true);

        return $response;
    }
}
