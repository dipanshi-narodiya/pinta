package com.pinta.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.firestore.DocumentSnapshot;
import com.pinta.app.R;
import com.pinta.app.adapters.PinsAdapter;
import com.pinta.app.models.Pin;
import com.pinta.app.utils.FirebaseHelper;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView rvPins;
    private SwipeRefreshLayout swipeRefresh;
    private ShimmerFrameLayout shimmerLayout;
    private ChipGroup chipGroupCategories;

    private final FirebaseHelper firebase = FirebaseHelper.getInstance();
    private PinsAdapter pinsAdapter;
    private final List<Pin> pins = new ArrayList<>();

    private static final String[] CATEGORIES = {
        "All", "Art", "Design", "Travel", "Food", "Fashion", "Home", "Photography", "Nature"
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        rvPins = view.findViewById(R.id.rv_pins);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        shimmerLayout = view.findViewById(R.id.shimmer_layout);
        chipGroupCategories = view.findViewById(R.id.chip_group_categories);

        setupRecyclerView();
        setupCategories();
        setupSwipeRefresh();
        loadPins();

        return view;
    }

    private void setupRecyclerView() {
        StaggeredGridLayoutManager layoutManager =
            new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        layoutManager.setGapStrategy(StaggeredGridLayoutManager.GAP_HANDLING_MOVE_ITEMS_BETWEEN_SPANS);
        rvPins.setLayoutManager(layoutManager);

        pinsAdapter = new PinsAdapter(pins, requireActivity());
        rvPins.setAdapter(pinsAdapter);

        // Infinite scroll
        rvPins.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView rv, int dx, int dy) {
                if (!rv.canScrollVertically(1)) {
                    loadMorePins();
                }
            }
        });
    }

    private void setupCategories() {
        for (String cat : CATEGORIES) {
            Chip chip = new Chip(requireContext());
            chip.setText(cat);
            chip.setCheckable(true);
            chip.setChecked(cat.equals("All"));
            chip.setOnCheckedChangeListener((v, checked) -> {
                if (checked) filterByCategory(cat);
            });
            chipGroupCategories.addView(chip);
        }
    }

    private void setupSwipeRefresh() {
        swipeRefresh.setColorSchemeResources(R.color.pinta_red);
        swipeRefresh.setOnRefreshListener(() -> {
            pins.clear();
            pinsAdapter.notifyDataSetChanged();
            loadPins();
        });
    }

    private void loadPins() {
        shimmerLayout.setVisibility(View.VISIBLE);
        shimmerLayout.startShimmer();

        firebase.getHomeFeed(new FirebaseHelper.OnCompleteListener<List<DocumentSnapshot>>() {
            @Override public void onSuccess(List<DocumentSnapshot> docs) {
                stopShimmer();
                pins.clear();
                for (DocumentSnapshot doc : docs) {
                    Pin p = doc.toObject(Pin.class);
                    if (p != null) { p.setId(doc.getId()); pins.add(p); }
                }
                pinsAdapter.notifyDataSetChanged();
            }
            @Override public void onFailure(String e) { stopShimmer(); }
        });
    }

    private void filterByCategory(String category) {
        // For production: add Firestore query by tag/category
        loadPins();
    }

    private void loadMorePins() {
        // Firestore pagination with last document cursor
    }

    private void stopShimmer() {
        shimmerLayout.stopShimmer();
        shimmerLayout.setVisibility(View.GONE);
        swipeRefresh.setRefreshing(false);
    }
}
