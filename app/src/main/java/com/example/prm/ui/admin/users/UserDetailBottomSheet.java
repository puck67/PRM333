package com.example.prm.ui.admin.users;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.prm.R;
import com.example.prm.models.admin.UserDetail;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class UserDetailBottomSheet extends BottomSheetDialogFragment {
    
    private UserDetail user;

    public static UserDetailBottomSheet newInstance(UserDetail user) {
        UserDetailBottomSheet fragment = new UserDetailBottomSheet();
        // You can pass user data via arguments if needed
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_user_detail, container, false);
        
        // TODO: Setup views and display user details
        TextView tvTitle = view.findViewById(R.id.tv_title);
        if (tvTitle != null) {
            tvTitle.setText("User Details");
        }
        
        return view;
    }
}
