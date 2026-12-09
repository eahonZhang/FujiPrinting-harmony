package com.asdc.fushi.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.asdc.fushi.R;
import com.asdc.fushi.widget.puzzleView.PuzzleEditView;

/* loaded from: classes.dex */
public final class EditPuzzlePhotoLayoutBinding implements ViewBinding {
    public final LinearLayout puzzleLl;
    public final RecyclerView puzzleRecycle;
    public final ActivityTopBinding puzzleTopView;
    public final PuzzleEditView puzzleView;
    private final RelativeLayout rootView;

    private EditPuzzlePhotoLayoutBinding(RelativeLayout relativeLayout, LinearLayout linearLayout, RecyclerView recyclerView, ActivityTopBinding activityTopBinding, PuzzleEditView puzzleEditView) {
        this.rootView = relativeLayout;
        this.puzzleLl = linearLayout;
        this.puzzleRecycle = recyclerView;
        this.puzzleTopView = activityTopBinding;
        this.puzzleView = puzzleEditView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public RelativeLayout getRoot() {
        return this.rootView;
    }

    public static EditPuzzlePhotoLayoutBinding inflate(LayoutInflater layoutInflater) {
        return inflate(layoutInflater, null, false);
    }

    public static EditPuzzlePhotoLayoutBinding inflate(LayoutInflater layoutInflater, ViewGroup viewGroup, boolean z) {
        View inflate = layoutInflater.inflate(R.layout.edit_puzzle_photo_layout, viewGroup, false);
        if (z) {
            viewGroup.addView(inflate);
        }
        return bind(inflate);
    }

    public static EditPuzzlePhotoLayoutBinding bind(View view) {
        int i = R.id.puzzle_ll;
        LinearLayout linearLayout = (LinearLayout) ViewBindings.findChildViewById(view, R.id.puzzle_ll);
        if (linearLayout != null) {
            i = R.id.puzzle_recycle;
            RecyclerView recyclerView = (RecyclerView) ViewBindings.findChildViewById(view, R.id.puzzle_recycle);
            if (recyclerView != null) {
                i = R.id.puzzle_top_view;
                View findChildViewById = ViewBindings.findChildViewById(view, R.id.puzzle_top_view);
                if (findChildViewById != null) {
                    ActivityTopBinding bind = ActivityTopBinding.bind(findChildViewById);
                    i = R.id.puzzle_view;
                    PuzzleEditView puzzleEditView = (PuzzleEditView) ViewBindings.findChildViewById(view, R.id.puzzle_view);
                    if (puzzleEditView != null) {
                        return new EditPuzzlePhotoLayoutBinding((RelativeLayout) view, linearLayout, recyclerView, bind, puzzleEditView);
                    }
                }
            }
        }
        throw new NullPointerException("Missing required view with ID: ".concat(view.getResources().getResourceName(i)));
    }
}
