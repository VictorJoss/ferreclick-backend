package com.victordev.ferreclickbackend.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.StringUtils;
import com.victordev.ferreclickbackend.exceptions.cloudinary.CloudinaryException;
import com.victordev.ferreclickbackend.exceptions.files.DeleteImageException;
import com.victordev.ferreclickbackend.service.ICloudinaryService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Implementación del servicio de Cloudinary que proporciona métodos para subir y eliminar archivos.
 */
@Service
public class CloudinayServiceImpl implements ICloudinaryService {

    private static final Pattern SIGNATURE_SEGMENT = Pattern.compile("s--[^/]+--");

    /**
     * Instancia de Cloudinary.
     */
    @Resource
    private Cloudinary cloudinary;

    /**
     * Sube un archivo a Cloudinary.
     * @param file Archivo a subir.
     * @param folderName Nombre de la carpeta en la que se guardará el archivo.
     * @return URL del archivo subido.
     */
    @Override
    public String uploadFile(MultipartFile file, String folderName) {
        try{
            Map uploadedFile = cloudinary.uploader().upload(file.getBytes(), getOptions(folderName));
            String publicId = (String) uploadedFile.get("public_id");
            return cloudinary.url().secure(true).generate(publicId);

        }catch (IOException e){
            throw new CloudinaryException("Error uploading file to Cloudinary", e);
        }
    }

    /**
     * Elimina un archivo de Cloudinary.
     * @param urlFile URL del archivo a eliminar.
     * @param folderName Nombre de la carpeta en la que se encuentra el archivo.
     */
    @Override
    public void deleteFile(String urlFile, String folderName) {
        try {
            String publicId = extractPublicId(urlFile, folderName);
            Map result = cloudinary.uploader().destroy(publicId, getOptions(folderName));

            if (!"ok".equals(result.get("result"))) {
                throw new CloudinaryException("Failed to delete file from Cloudinary. Response: " + result);
            }
        } catch (IOException e) {
            throw new CloudinaryException("Error deleting file from Cloudinary", e);
        }
    }

    /**
     * Obtiene las opciones para subir o eliminar un archivo.
     * @param folderName Nombre de la carpeta en la que se guardará o se encuentra el archivo.
     * @return Opciones para subir o eliminar un archivo.
     */
    private Map<String, Object> getOptions(String folderName){
        Map<String, Object> options = new HashMap<>();
        options.put("folder", folderName);
        return options;
    }

    /**
     * Extrae el public ID relativo a {@code folderName} de una URL de Cloudinary.
     * Se ignoran el segmento de firma, las transformaciones, la versión y los parámetros de consulta.
     * @param url URL del archivo en Cloudinary.
     * @param folderName Carpeta configurada para el archivo.
     * @return Public ID relativo a la carpeta.
     */
    private String extractPublicId(String url, String folderName) {
        if (url == null || url.isBlank()) {
            throw new DeleteImageException("The image URL cannot be null or empty");
        }
        if (folderName == null || folderName.isBlank()) {
            throw new DeleteImageException("The Cloudinary folder cannot be null or empty");
        }

        String path = url;
        int queryIndex = path.indexOf('?');
        if (queryIndex >= 0) {
            path = path.substring(0, queryIndex);
        }
        int fragmentIndex = path.indexOf('#');
        if (fragmentIndex >= 0) {
            path = path.substring(0, fragmentIndex);
        }

        String uploadPrefix = "/upload/";
        int uploadIndex = path.indexOf(uploadPrefix);
        if (uploadIndex < 0) {
            throw new DeleteImageException("The image URL does not contain '/upload/': " + url);
        }

        String[] segments = splitSegments(path.substring(uploadIndex + uploadPrefix.length()));
        String[] folderSegments = splitSegments(folderName);
        if (folderSegments.length == 0) {
            throw new DeleteImageException("The Cloudinary folder is invalid: " + folderName);
        }

        for (int i = 0; i <= segments.length - folderSegments.length; i++) {
            if (!startsWithFolder(segments, i, folderSegments) || !isPrelude(segments, i)) {
                continue;
            }

            String[] publicIdSegments = Arrays.copyOfRange(segments, i + folderSegments.length, segments.length);
            if (publicIdSegments.length == 0) {
                continue;
            }

            String publicId = removeFormat(String.join("/", publicIdSegments));
            if (!publicId.isEmpty()) {
                return publicId;
            }
        }

        throw new DeleteImageException(
                "Could not extract a public ID relative to folder '" + folderName + "' from URL: " + url);
    }

    private String[] splitSegments(String value) {
        return Arrays.stream(value.split("/"))
                .filter(segment -> !segment.isEmpty())
                .toArray(String[]::new);
    }

    private boolean startsWithFolder(String[] segments, int startIndex, String[] folderSegments) {
        for (int i = 0; i < folderSegments.length; i++) {
            if (!folderSegments[i].equals(segments[startIndex + i])) {
                return false;
            }
        }
        return true;
    }

    private boolean isPrelude(String[] segments, int folderStartIndex) {
        for (int i = 0; i < folderStartIndex; i++) {
            String segment = segments[i];
            if (!SIGNATURE_SEGMENT.matcher(segment).matches()
                    && !StringUtils.startWithVersionString(segment)
                    && !segment.contains("_")
                    && !segment.contains(":")) {
                return false;
            }
        }
        return true;
    }

    private String removeFormat(String identifier) {
        int lastSlash = identifier.lastIndexOf('/');
        int lastDot = identifier.lastIndexOf('.');
        return lastDot > lastSlash && lastDot < identifier.length() - 1
                ? identifier.substring(0, lastDot)
                : identifier;
    }
}
