package com.pinta.app.utils;

import android.net.Uri;
import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.pinta.app.models.Board;
import com.pinta.app.models.Comment;
import com.pinta.app.models.Pin;
import com.pinta.app.models.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FirebaseHelper {

    private static final String TAG = "FirebaseHelper";
    public static final String USERS_COL = "users";
    public static final String PINS_COL = "pins";
    public static final String BOARDS_COL = "boards";
    public static final String COMMENTS_COL = "comments";

    private final FirebaseAuth mAuth;
    private final FirebaseFirestore mDb;
    private final FirebaseStorage mStorage;

    private static FirebaseHelper instance;

    public static FirebaseHelper getInstance() {
        if (instance == null) instance = new FirebaseHelper();
        return instance;
    }

    private FirebaseHelper() {
        mAuth = FirebaseAuth.getInstance();
        mDb = FirebaseFirestore.getInstance();
        mStorage = FirebaseStorage.getInstance();
    }

    // ─── Auth ────────────────────────────────────────────────────────────────

    public FirebaseUser getCurrentUser() { return mAuth.getCurrentUser(); }

    public boolean isLoggedIn() { return mAuth.getCurrentUser() != null; }

    public void signUp(String email, String password, String name, OnCompleteListener<Void> listener) {
        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> {
                FirebaseUser firebaseUser = result.getUser();
                if (firebaseUser == null) { listener.onFailure("Sign up failed"); return; }
                User user = new User(firebaseUser.getUid(), name, email);
                mDb.collection(USERS_COL).document(firebaseUser.getUid())
                    .set(user)
                    .addOnSuccessListener(v -> listener.onSuccess(null))
                    .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
            })
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void signIn(String email, String password, OnCompleteListener<Void> listener) {
        mAuth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener(r -> listener.onSuccess(null))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void signOut() { mAuth.signOut(); }

    // ─── User ────────────────────────────────────────────────────────────────

    public void getUser(String uid, OnCompleteListener<User> listener) {
        mDb.collection(USERS_COL).document(uid).get()
            .addOnSuccessListener(doc -> {
                User user = doc.toObject(User.class);
                if (user != null) user.setUid(doc.getId());
                listener.onSuccess(user);
            })
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void updateUser(String uid, Map<String, Object> updates, OnCompleteListener<Void> listener) {
        mDb.collection(USERS_COL).document(uid).update(updates)
            .addOnSuccessListener(v -> listener.onSuccess(null))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void followUser(String targetUid, OnCompleteListener<Void> listener) {
        String currentUid = getCurrentUser().getUid();
        mDb.collection(USERS_COL).document(targetUid)
            .update("followers", FieldValue.arrayUnion(currentUid));
        mDb.collection(USERS_COL).document(currentUid)
            .update("following", FieldValue.arrayUnion(targetUid))
            .addOnSuccessListener(v -> listener.onSuccess(null))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void unfollowUser(String targetUid, OnCompleteListener<Void> listener) {
        String currentUid = getCurrentUser().getUid();
        mDb.collection(USERS_COL).document(targetUid)
            .update("followers", FieldValue.arrayRemove(currentUid));
        mDb.collection(USERS_COL).document(currentUid)
            .update("following", FieldValue.arrayRemove(targetUid))
            .addOnSuccessListener(v -> listener.onSuccess(null))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void searchUsers(String query, OnCompleteListener<List<DocumentSnapshot>> listener) {
        mDb.collection(USERS_COL)
            .whereGreaterThanOrEqualTo("displayName", query)
            .whereLessThanOrEqualTo("displayName", query + "\uf8ff")
            .limit(20)
            .get()
            .addOnSuccessListener(snap -> listener.onSuccess(snap.getDocuments()))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    // ─── Pins ────────────────────────────────────────────────────────────────

    public void createPin(Pin pin, OnCompleteListener<String> listener) {
        mDb.collection(PINS_COL).add(pin)
            .addOnSuccessListener(ref -> {
                ref.update("id", ref.getId());
                mDb.collection(USERS_COL).document(pin.getUserId())
                    .update("pinCount", FieldValue.increment(1));
                listener.onSuccess(ref.getId());
            })
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void getHomeFeed(OnCompleteListener<List<DocumentSnapshot>> listener) {
        mDb.collection(PINS_COL)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
            .get()
            .addOnSuccessListener(snap -> listener.onSuccess(snap.getDocuments()))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void getPinsByUser(String uid, OnCompleteListener<List<DocumentSnapshot>> listener) {
        mDb.collection(PINS_COL)
            .whereEqualTo("userId", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener(snap -> listener.onSuccess(snap.getDocuments()))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void searchPins(String query, OnCompleteListener<List<DocumentSnapshot>> listener) {
        mDb.collection(PINS_COL)
            .whereGreaterThanOrEqualTo("title", query)
            .whereLessThanOrEqualTo("title", query + "\uf8ff")
            .limit(30)
            .get()
            .addOnSuccessListener(snap -> listener.onSuccess(snap.getDocuments()))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void savePin(String pinId, OnCompleteListener<Void> listener) {
        String uid = getCurrentUser().getUid();
        mDb.collection(PINS_COL).document(pinId)
            .update("savedBy", FieldValue.arrayUnion(uid),
                    "saveCount", FieldValue.increment(1))
            .addOnSuccessListener(v -> listener.onSuccess(null))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void unsavePin(String pinId, OnCompleteListener<Void> listener) {
        String uid = getCurrentUser().getUid();
        mDb.collection(PINS_COL).document(pinId)
            .update("savedBy", FieldValue.arrayRemove(uid),
                    "saveCount", FieldValue.increment(-1))
            .addOnSuccessListener(v -> listener.onSuccess(null))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void deletePin(String pinId, String userId, OnCompleteListener<Void> listener) {
        mDb.collection(PINS_COL).document(pinId).delete()
            .addOnSuccessListener(v -> {
                mDb.collection(USERS_COL).document(userId)
                    .update("pinCount", FieldValue.increment(-1));
                listener.onSuccess(null);
            })
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    // ─── Boards ──────────────────────────────────────────────────────────────

    public void createBoard(Board board, OnCompleteListener<String> listener) {
        mDb.collection(BOARDS_COL).add(board)
            .addOnSuccessListener(ref -> {
                ref.update("id", ref.getId());
                listener.onSuccess(ref.getId());
            })
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void getBoardsByUser(String uid, OnCompleteListener<List<DocumentSnapshot>> listener) {
        mDb.collection(BOARDS_COL)
            .whereEqualTo("userId", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener(snap -> listener.onSuccess(snap.getDocuments()))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void addPinToBoard(String boardId, String pinId, OnCompleteListener<Void> listener) {
        mDb.collection(BOARDS_COL).document(boardId)
            .update("pinIds", FieldValue.arrayUnion(pinId),
                    "pinCount", FieldValue.increment(1))
            .addOnSuccessListener(v -> listener.onSuccess(null))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    // ─── Comments ────────────────────────────────────────────────────────────

    public void addComment(Comment comment, OnCompleteListener<String> listener) {
        mDb.collection(COMMENTS_COL).add(comment)
            .addOnSuccessListener(ref -> {
                ref.update("id", ref.getId());
                mDb.collection(PINS_COL).document(comment.getPinId())
                    .update("commentCount", FieldValue.increment(1));
                listener.onSuccess(ref.getId());
            })
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void getComments(String pinId, OnCompleteListener<List<DocumentSnapshot>> listener) {
        mDb.collection(COMMENTS_COL)
            .whereEqualTo("pinId", pinId)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener(snap -> listener.onSuccess(snap.getDocuments()))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    // ─── Storage ─────────────────────────────────────────────────────────────

    public void uploadImage(Uri imageUri, String folder, OnCompleteListener<String> listener) {
        String filename = UUID.randomUUID().toString() + ".jpg";
        StorageReference ref = mStorage.getReference().child(folder + "/" + filename);
        ref.putFile(imageUri)
            .addOnSuccessListener(task ->
                ref.getDownloadUrl()
                    .addOnSuccessListener(uri -> listener.onSuccess(uri.toString()))
                    .addOnFailureListener(e -> listener.onFailure(e.getMessage())))
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    // ─── Interface ───────────────────────────────────────────────────────────

    public interface OnCompleteListener<T> {
        void onSuccess(T result);
        void onFailure(String error);
    }
}
