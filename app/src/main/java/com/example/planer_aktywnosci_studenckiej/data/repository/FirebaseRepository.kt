package com.example.planer_aktywnosci_studenckiej.data.repository

import com.example.planer_aktywnosci_studenckiej.data.model.StudentActivity
import com.example.planer_aktywnosci_studenckiej.data.model.Subject
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private val subjectsCollection = firestore.collection("subjects")

    fun getSubjects(): Flow<List<Subject>> = callbackFlow {
        val subscription = subjectsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val subjects = snapshot?.toObjects(Subject::class.java) ?: emptyList()
            trySend(subjects)
        }
        awaitClose { subscription.remove() }
    }

    suspend fun addSubject(subject: Subject) {
        try {
            val newDocRef = subjectsCollection.document()
            val subjectWithId = subject.copy(id = newDocRef.id)
            newDocRef.set(subjectWithId).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getActivitiesForSubject(subjectId: String): Flow<List<StudentActivity>> = callbackFlow {
        val subscription = subjectsCollection.document(subjectId)
            .collection("activities")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val activities = snapshot?.toObjects(StudentActivity::class.java) ?: emptyList()
                trySend(activities)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun addActivity(activity: StudentActivity) {
        try {
            val docRef = subjectsCollection.document(activity.subjectId)
                .collection("activities")
                .document()
            val activityWithId = activity.copy(id = docRef.id)
            docRef.set(activityWithId).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getAllActivities(): Flow<List<StudentActivity>> = callbackFlow {
        val subscription = firestore.collectionGroup("activities")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.toObjects(StudentActivity::class.java) ?: emptyList()
                trySend(list)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun toggleActivityCompletion(activity: StudentActivity) {
        try {
            val docRef = subjectsCollection.document(activity.subjectId)
                .collection("activities")
                .document(activity.id)

            docRef.update("completed", !activity.isCompleted).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteActivity(activity: StudentActivity) {
        try {
            subjectsCollection.document(activity.subjectId)
                .collection("activities")
                .document(activity.id)
                .delete()
                .await()
        } catch (e: Exception) { e.printStackTrace() }
    }

    suspend fun deleteSubject(subjectId: String) {
        try {
            subjectsCollection.document(subjectId).delete().await()
        } catch (e: Exception) { e.printStackTrace() }
    }

    suspend fun updateSubjectColor(subjectId: String, newColor: Int) {
        try {
            firestore.collection("subjects")
                .document(subjectId)
                .update("color", newColor)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun updateActivity(activity: StudentActivity) {
        try {
            firestore.collection("subjects")
                .document(activity.subjectId)
                .collection("activities")
                .document(activity.id)
                .set(activity)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteSubjectWithActivities(subjectId: String) {
        try {
            val activitiesSnapshot = subjectsCollection.document(subjectId)
                .collection("activities")
                .get()
                .await()

            for (document in activitiesSnapshot.documents) {
                document.reference.delete().await()
            }

            subjectsCollection.document(subjectId).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}