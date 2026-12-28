package tj.rustam.vozcall.contacts

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import tj.rustam.vozcall.auth.PhoneAuthService

data class DeviceContact(
    val name: String,
    val normalizedPhone: String,
    val isRegisteredOnVozcall: Boolean = false
)

class ContactsSyncService(
    private val context: Context,
    private val phoneAuthService: PhoneAuthService = PhoneAuthService()
) {
    fun hasContactsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun loadDeviceContacts(): List<DeviceContact> {
        if (!hasContactsPermission()) return emptyList()

        val contactsByPhone = linkedMapOf<String, DeviceContact>()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )

        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
        )?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

            while (cursor.moveToNext()) {
                val rawName = cursor.getString(nameIdx)?.trim().orEmpty()
                val rawNumber = cursor.getString(numberIdx).orEmpty()
                val normalized = phoneAuthService.normalizePhone(rawNumber)
                if (normalized.isEmpty()) continue

                val displayName = rawName.ifEmpty { normalized }
                contactsByPhone.putIfAbsent(
                    normalized,
                    DeviceContact(name = displayName, normalizedPhone = normalized)
                )
            }
        }

        return contactsByPhone.values.toList()
    }

    fun markRegisteredUsers(
        contacts: List<DeviceContact>,
        registeredPhones: Set<String>
    ): List<DeviceContact> {
        return contacts.map { contact ->
            contact.copy(isRegisteredOnVozcall = contact.normalizedPhone in registeredPhones)
        }
    }
}
