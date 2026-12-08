package com.example.repairconnect.data

import com.example.repairconnect.model.CustomerAddress
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class CustomerAddressRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private fun addressesCollection() =
        db.collection("users")
            .document(auth.currentUser?.uid ?: "")
            .collection("savedAddresses")

    fun addAddress(
        address: CustomerAddress,
        onResult: (Boolean, String?) -> Unit
    ) {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            onResult(false, "Please log in first")
            return
        }

        val document = addressesCollection().document()

        val newAddress = address.copy(
            id = document.id,
            isSelected = false
        )

        document.set(newAddress)
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener {
                onResult(false, it.message)
            }
    }

    fun listenToAddresses(
        onAddressesChanged: (List<CustomerAddress>) -> Unit,
        onError: (String?) -> Unit
    ): ListenerRegistration? {

        if (auth.currentUser == null) {
            onError("Please log in first")
            return null
        }

        return addressesCollection()
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onError(error.message)
                    return@addSnapshotListener
                }

                val addresses = snapshot?.documents?.mapNotNull {
                    it.toObject(CustomerAddress::class.java)
                } ?: emptyList()

                onAddressesChanged(addresses)
            }
    }

    fun selectAddress(
        address: CustomerAddress,
        onResult: (Boolean, String?) -> Unit
    ) {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            onResult(false, "Please log in first")
            return
        }

        val collection = addressesCollection()
        val batch = db.batch()

        collection.get()
            .addOnSuccessListener { snapshot ->

                snapshot.documents.forEach { document ->
                    batch.update(
                        document.reference,
                        "isSelected",
                        document.id == address.id
                    )
                }

                val userDocument = db.collection("users")
                    .document(uid)

                batch.update(
                    userDocument,
                    mapOf(
                        "selectedAddressId" to address.id,
                        "selectedAddressName" to address.addressName,
                        "selectedFullAddress" to address.fullAddress,
                        "selectedAddressPhone" to address.phoneNumber
                    )
                )

                batch.commit()
                    .addOnSuccessListener {
                        onResult(true, null)
                    }
                    .addOnFailureListener {
                        onResult(false, it.message)
                    }
            }
            .addOnFailureListener {
                onResult(false, it.message)
            }
    }

    fun deleteAddress(
        addressId: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (auth.currentUser == null) {
            onResult(false, "Please log in first")
            return
        }

        addressesCollection()
            .document(addressId)
            .delete()
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener {
                onResult(false, it.message)
            }
    }
}