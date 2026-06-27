package org.jxxy.debug.notebook.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.jxxy.debug.common.base.BaseViewModel
import org.jxxy.debug.common.network.ApiClient
import org.jxxy.debug.common.data.PreferencesManager
import org.jxxy.debug.notebook.pojo.Note
import org.jxxy.debug.notebook.pojo.NoteResponse
import java.io.IOException

class NotebookViewModel(private val prefs: PreferencesManager) : BaseViewModel() {

    private val gson = Gson()

    private val _notes = MutableLiveData<List<Note>>()
    val notes: LiveData<List<Note>> = _notes

    private val _markdownContent = MutableLiveData<String?>()
    val markdownContent: LiveData<String?> = _markdownContent

    private val _event = MutableLiveData<String?>()
    val event: LiveData<String?> = _event

    fun fetchNotes() {
        launchOnIO {
            try {
                val url = HttpUrl.Builder()
                    .scheme(ApiClient.SCHEME)
                    .host(ApiClient.BASE_HOST)
                    .port(ApiClient.BASE_PORT)
                    .addEncodedPathSegment("note")
                    .addEncodedPathSegment("getMyAllNotes")
                    .build()
                val token = prefs.token
                val request = Request.Builder()
                    .header("satoken", token)
                    .url(url)
                    .build()
                val response = ApiClient.client.newCall(request).execute()
                if (response.isSuccessful) {
                    val body = response.body?.string()
                    if (body != null) {
                        val noteResponse = gson.fromJson(body, NoteResponse::class.java)
                        if (noteResponse.code == 200) {
                            _notes.postValue(noteResponse.data)
                        }
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    fun renameNote(noteId: Int, newName: String) {
        launchOnIO {
            try {
                val url = HttpUrl.Builder()
                    .scheme(ApiClient.SCHEME)
                    .host(ApiClient.BASE_HOST)
                    .port(ApiClient.BASE_PORT)
                    .addEncodedPathSegment("note")
                    .addEncodedPathSegment("renameById")
                    .addQueryParameter("noteId", "$noteId")
                    .addQueryParameter("newName", newName)
                    .build()
                val request = Request.Builder().url(url).build()
                val response = ApiClient.client.newCall(request).execute()
                if (response.isSuccessful) {
                    _event.postValue("rename_success")
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    fun saveNote(noteId: Int, title: String, markdownText: String) {
        launchOnIO {
            try {
                val requestBody = markdownText.toRequestBody("text/markdown".toMediaType())
                val url = HttpUrl.Builder()
                    .scheme(ApiClient.SCHEME)
                    .host(ApiClient.BASE_HOST)
                    .port(ApiClient.BASE_PORT)
                    .addEncodedPathSegment("note")
                    .addEncodedPathSegment("saveById")
                    .addQueryParameter("noteId", "$noteId")
                    .build()
                val multipartBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("file", "note.md", requestBody)
                    .build()
                val request = Request.Builder()
                    .url(url)
                    .post(multipartBody)
                    .build()
                val response = ApiClient.client.newCall(request).execute()
                if (response.isSuccessful) {
                    _event.postValue("save_success")
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    fun createNewNote() {
        launchOnIO {
            try {
                val list = listOf("# First", "## Second", "### Third")
                val markdownContent = list.joinToString("\n")
                val requestBody = markdownContent.toRequestBody("text/markdown".toMediaType())
                val url = HttpUrl.Builder()
                    .scheme(ApiClient.SCHEME)
                    .host(ApiClient.BASE_HOST)
                    .port(ApiClient.BASE_PORT)
                    .addEncodedPathSegment("note")
                    .addEncodedPathSegment("saveById")
                    .addQueryParameter("noteId", "-1")
                    .build()
                val multipartBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("file", "note.md", requestBody)
                    .build()
                val token = prefs.token
                val request = Request.Builder()
                    .url(url)
                    .header("satoken", token)
                    .post(multipartBody)
                    .build()
                val response = ApiClient.client.newCall(request).execute()
                if (response.isSuccessful) {
                    _event.postValue("new_success")
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    fun downloadMarkdown(url: String) {
        launchOnIO {
            try {
                val request = Request.Builder().url(url).build()
                val response = ApiClient.client.newCall(request).execute()
                if (response.isSuccessful) {
                    _markdownContent.postValue(response.body?.string())
                } else {
                    _markdownContent.postValue(null)
                }
            } catch (e: IOException) {
                e.printStackTrace()
                _markdownContent.postValue(null)
            }
        }
    }
}
