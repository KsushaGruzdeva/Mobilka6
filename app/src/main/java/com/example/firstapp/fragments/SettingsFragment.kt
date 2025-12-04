package com.example.firstapp.fragments

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.firstapp.CharacterViewModel
import com.example.firstapp.data.SettingsManager
import com.example.firstapp.databinding.FragmentSettingsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var settingsManager: SettingsManager
    private lateinit var viewModel: CharacterViewModel

    private var backupUri: Uri? = null

    private val PASSWORD_KEY = "user_password"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        settingsManager = SettingsManager(requireContext())
        viewModel = ViewModelProvider(requireActivity())[CharacterViewModel::class.java]
        viewModel.loadCharacters()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadSettings()
        setupListeners()
    }

    private fun loadSettings() {
        lifecycleScope.launch {
            binding.switchDarkTheme.isChecked = settingsManager.getDarkTheme().first()
            binding.etEmail.setText(settingsManager.getEmail().first())
            binding.switchNotifications.isChecked = settingsManager.getNotifications().first()
            binding.etBackupFilename.setText(settingsManager.getBackupFilename().first())

            val savedUri = settingsManager.getBackupUri().first()
            backupUri = savedUri?.let { Uri.parse(it) }

            applyTheme(binding.switchDarkTheme.isChecked)
            updateBackupInfo()
        }
    }

    private fun applyTheme(isDark: Boolean) {
        AppCompatDelegate.setDefaultNightMode(
            if (isDark) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }

    private fun setupListeners() {
        binding.switchDarkTheme.setOnCheckedChangeListener { _, isDark ->
            lifecycleScope.launch {
                settingsManager.saveDarkTheme(isDark)
                applyTheme(isDark)
                showToast("Тема сохранена")
            }
        }

        binding.btnSaveEmail.setOnClickListener {
            lifecycleScope.launch {
                val email = binding.etEmail.text.toString()
                settingsManager.saveEmail(email)
                showToast("Email сохранён")
            }
        }

        binding.switchNotifications.setOnCheckedChangeListener { _, enabled ->
            lifecycleScope.launch {
                settingsManager.saveNotifications(enabled)
                showToast("Уведомления обновлены")
            }
        }

        binding.btnChangePassword.setOnClickListener {
            changePassword()
        }

        binding.btnCreateBackup.setOnClickListener {
            lifecycleScope.launch { createBackup() }
        }

        binding.btnDeleteBackup.setOnClickListener {
            lifecycleScope.launch { deleteBackup() }
        }

        binding.btnRestoreBackup.setOnClickListener {
            lifecycleScope.launch { restoreBackup() }
        }
    }

    private fun changePassword() {
        val oldPassword = binding.etOldPassword.text.toString()
        val newPassword = binding.etNewPassword.text.toString()

        val prefs = requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val savedPassword = prefs.getString(PASSWORD_KEY, "")

        if (savedPassword != null && savedPassword.isNotEmpty() && oldPassword != savedPassword) {
            showToast("Старый пароль неверный")
            return
        }

        if (newPassword.isEmpty()) {
            showToast("Новый пароль не может быть пустым")
            return
        }

        prefs.edit().putString(PASSWORD_KEY, newPassword).apply()
        showToast("Пароль изменён")
        binding.etOldPassword.text?.clear()
        binding.etNewPassword.text?.clear()
    }

    private suspend fun createBackup() = withContext(Dispatchers.IO) {
        val filename = binding.etBackupFilename.text.toString().ifEmpty { "backup.txt" }
        val content = getBackupContent()

        val uri = saveBackupToDownloads(filename, content) ?: run {
            showToast("Ошибка создания бэкапа")
            return@withContext
        }

        backupUri = uri
        settingsManager.saveBackupFilename(filename)
        settingsManager.saveBackupUri(uri.toString())

        File(requireContext().filesDir, "backup_internal.txt").writeText(content)

        withContext(Dispatchers.Main) {
            updateBackupInfo()
            showToast("Бэкап создан")
        }
    }

    private suspend fun saveBackupToDownloads(filename: String, content: String): Uri? {
        val resolver = requireContext().contentResolver
        val cv = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }

        val uri = resolver.insert(MediaStore.Files.getContentUri("external"), cv) ?: return null

        resolver.openOutputStream(uri)?.use { output ->
            output.write(content.toByteArray())
        }

        return uri
    }

    private suspend fun deleteBackup() {
        val uri = backupUri
        if (uri == null) {
            showToast("Бэкап не найден")
            return
        }

        val resolver = requireContext().contentResolver

        try {
            resolver.openInputStream(uri)?.use { input ->
                File(requireContext().filesDir, "backup_internal.txt").outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            val rows = resolver.delete(uri, null, null)
            if (rows > 0) {
                backupUri = null
                settingsManager.saveBackupUri("")
                showToast("Бэкап удалён")
            } else {
                showToast("Не удалось удалить файл")
            }
        } catch (e: Exception) {
            showToast("Ошибка: ${e.message}")
        }

        updateBackupInfo()
    }

    private suspend fun restoreBackup() = withContext(Dispatchers.IO) {
        val internal = File(requireContext().filesDir, "backup_internal.txt")
        if (!internal.exists()) {
            showToast("Внутренняя копия отсутствует")
            return@withContext
        }

        val content = internal.readText()
        val filename = binding.etBackupFilename.text.toString().ifEmpty { "backup.txt" }

        val resolver = requireContext().contentResolver

        val uriToWrite = if (backupUri == null || !uriExists(resolver, backupUri!!)) {
            saveBackupToDownloads(filename, content)
        } else {
            backupUri
        } ?: run {
            showToast("Ошибка восстановления")
            return@withContext
        }

        resolver.openOutputStream(uriToWrite)?.use { output ->
            output.write(content.toByteArray())
        }

        backupUri = uriToWrite
        settingsManager.saveBackupUri(uriToWrite.toString())

        withContext(Dispatchers.Main) {
            deleteInternalBackupCopy()
            updateBackupInfo()
            showToast("Восстановлено")
        }
    }

    private fun deleteInternalBackupCopy() {
        val internalCopy = File(requireContext().filesDir, "backup_internal.txt")
        if (internalCopy.exists()) {
            if (internalCopy.delete()) {
                Toast.makeText(requireContext(), "Внутренняя копия удалена", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Не удалось удалить внутреннюю копию", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(requireContext(), "Внутренняя копия отсутствует", Toast.LENGTH_SHORT).show()
        }

        updateBackupInfo()
    }

    private fun uriExists(resolver: ContentResolver, uri: Uri): Boolean {
        return try {
            resolver.openInputStream(uri)?.close()
            true
        } catch (e: Exception) {
            false
        }
    }


    private suspend fun getBackupContent(): String {
        val email = binding.etEmail.text.toString()
        val notifications = binding.switchNotifications.isChecked
        val theme = binding.switchDarkTheme.isChecked

        val chars = viewModel.characters.value.orEmpty()

        return buildString {
            appendLine("=== Настройки ===")
            appendLine("Email: $email")
            appendLine("Уведомления: $notifications")
            appendLine("Тёмная тема: $theme")
            appendLine()
            appendLine("=== Персонажи ===")
            if (chars.isEmpty()) appendLine("Список пуст")
            else chars.forEach { c ->
                appendLine("ID: ${c._id}, Name: ${c.name}, ImageUrl: ${c.imageUrl}")
            }
        }
    }

    private fun updateBackupInfo() {
        binding.txtBackupInfo.text =
            backupUri?.toString() ?: "Бэкап отсутствует"
    }

    private fun showToast(msg: String) {
        lifecycleScope.launch(Dispatchers.Main) {
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}