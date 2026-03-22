package com.pinta.app.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentSnapshot;
import com.pinta.app.R;
import com.pinta.app.adapters.PinsAdapter;
import com.pinta.app.models.Pin;
import com.pinta.app.utils.FirebaseHelper;

import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment {

    private TextInputEditText etSearch;
    private RecyclerView rvResults;

    private final FirebaseHelper firebase = FirebaseHelper.getInstance();
    private PinsAdapter pinsAdapter;
    private final List<Pin> pins = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);

        etSearch = view.findViewById(R.id.et_search);
        rvResults = view.findViewById(R.id.rv_results);

        pinsAdapter = new PinsAdapter(pins, requireActivity());
        rvResults.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        rvResults.setAdapter(pinsAdapter);

        // Load initial trending pins
        firebase.getHomeFeed(new FirebaseHelper.OnCompleteListener<List<DocumentSnapshot>>() {
            @Override public void onSuccess(List<DocumentSnapshot> docs) {
                pins.clear();
                for (DocumentSnapshot doc : docs) {
                    Pin p = doc.toObject(Pin.class);
                    if (p != null) { p.setId(doc.getId()); pins.add(p); }
                }
                pinsAdapter.notifyDataSetChanged();
            }
            @Override public void onFailure(String e) {}
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                if (query.length() >= 2) searchPins(query);
            }
        });

        return view;
    }

    private void searchPins(String query) {
        firebase.searchPins(query, new FirebaseHelper.OnCompleteListener<List<DocumentSnapshot>>() {
            @Override public void onSuccess(List<DocumentSnapshot> docs) {
                pins.clear();
                for (DocumentSnapshot doc : docs) {
                    Pin p = doc.toObject(Pin.class);
                    if (p != null) { p.setId(doc.getId()); pins.add(p); }
                }
                pinsAdapter.notifyDataSetChanged();
            }
            @Override public void onFailure(String e) {}
        });
    }
}
