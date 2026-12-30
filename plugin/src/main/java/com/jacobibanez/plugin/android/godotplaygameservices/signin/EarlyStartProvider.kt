package com.jacobibanez.plugin.android.godotplaygameservices.signin

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.util.Log
import com.google.android.gms.games.PlayGamesSdk
import java.io.File

/**
 * Studio patch (ud3). The SDK signs in silently only when an activity is created after PlayGamesSdk.initialize(), which
 * is before any Godot code runs. Its own provider does that for everybody; this one replaces it and does so only on a
 * device where the player has signed in before, so nothing contacts Play Games until the game asks for it once.
 */
class EarlyStartProvider : ContentProvider() {

    override fun onCreate(): Boolean {
        val app = context?.applicationContext ?: return false
        if (signedInBefore(app)) {
            Log.d(TAG, "Signed in before: starting the Play Games SDK")
            PlayGamesSdk.initialize(app)
        }
        return true
    }

    override fun query(
        uri: Uri, projection: Array<String>?, selection: String?, selectionArgs: Array<String>?, sortOrder: String?
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?): Int = 0

    companion object {
        private const val TAG = "EarlyStartProvider"

        /** Outside backups: a restored copy on another device starts without it. */
        private fun marker(context: Context) = File(context.noBackupFilesDir, "play_games_signed_in")

        fun signedInBefore(context: Context) = marker(context).exists()

        /** Called after every successful sign-in. */
        fun remember(context: Context) {
            try {
                marker(context).createNewFile()
            } catch (e: java.io.IOException) {
                Log.w(TAG, "Cannot remember the sign-in", e)
            }
        }
    }
}
