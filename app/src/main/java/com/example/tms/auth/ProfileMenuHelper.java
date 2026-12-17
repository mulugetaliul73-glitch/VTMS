package com.example.tms.auth;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.PopupMenu;

public final class ProfileMenuHelper {

    private ProfileMenuHelper() {
    }

    public static void showProfileMenu(Activity activity, View anchorView) {
        PopupMenu popupMenu = new PopupMenu(activity, anchorView);
        popupMenu.getMenu().add(0, 1, 0, "Change Password");

        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) {
                activity.startActivity(new Intent(activity, ChangePasswordActivity.class));
                return true;
            }
            return false;
        });

        popupMenu.show();
    }
}
