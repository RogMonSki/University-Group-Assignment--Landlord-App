package com.mintakaaaa.teamproject

import android.content.Context
import java.io.File

/*
    MapStyle template used from https://github.com/TonyGnk/map-libre-demo/tree/master
    Credits: Antonis Giannakovitis @ https://github.com/TonyGnk
 */
class MapStyle (private val context: Context) {
    // Result wrapper for style setup operations
    sealed class StyleSetupResult {
        data class Success(val styleFile: File) : StyleSetupResult()
        data class Error(val exception: Exception) : StyleSetupResult()
    }

    /**
     * Main entry point for setting up the map style
     * Returns a StyleSetupResult indicating success or failure
     */
    fun setupStyle(): StyleSetupResult {
        return try {
            // Copy both style and mbtiles files to internal storage
            val styleFile = copyAssetToInternal(STYLE_FILENAME)
            val mbtilesFile = copyAssetToInternal(MBTILES_FILENAME)

            // Update the style file with correct mbtiles path
            updateStyleFileUri(styleFile, mbtilesFile)
            StyleSetupResult.Success(styleFile)
        } catch (e: Exception) {
            print("Bugger")
            StyleSetupResult.Error(e)
        }
    }

    /**
     * Utility function to copy assets to internal storage
     * @param assetFileName Name of the file in assets directory
     * @return File object pointing to the copied file
     */
    private fun copyAssetToInternal(assetFileName: String): File {
        context.assets.open(assetFileName).use { input ->
            val outputFile = File(context.filesDir, assetFileName)
            outputFile.outputStream().use { output ->
                input.copyTo(output)
            }
            return outputFile
        }
    }

    /**
     * Updates the style file with the correct mbtiles URI
     * @param styleFile The style file to update
     * @param mbtilesFile The mbtiles file reference to insert
     */
    private fun updateStyleFileUri(styleFile: File, mbtilesFile: File) {
        val styleContent = styleFile.readText()
        val updatedContent = styleContent.replace(
            FILE_URI_PLACEHOLDER,
            "mbtiles:///${mbtilesFile.absolutePath}"
        )
        styleFile.writeText(updatedContent)
    }

    companion object {
        private const val STYLE_FILENAME = "style.json"
        private const val MBTILES_FILENAME = "osm-2020-02-10-v3.11_england_sheffield.mbtiles"
        private const val FILE_URI_PLACEHOLDER = "___FILE_URI___"
    }
}
