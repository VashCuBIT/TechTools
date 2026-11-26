package com.techtools.app.ui.tools;

import com.techtools.app.R;

import android.content.ActivityNotFoundException;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.widget.ImageView;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import com.google.android.material.button.MaterialButton;
import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;

public final class PhotoFragment extends InstrumentFragment {
    private File directory;
    private String pending;
    private final ActivityResultLauncher<Uri> camera = registerForActivityResult(
            new ActivityResultContracts.TakePicture(), this::finishCapture);

    @Override public void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        if (state != null) pending = state.getString("pendingPhoto");
        directory = new File(requireContext().getFilesDir(), "photos");
    }

    @Override public void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("pendingPhoto", pending);
    }

    @Override protected void configure() {
        action("Tirar fotografia", this::capture);
        MaterialButton album = new MaterialButton(requireContext());
        album.setText(R.string.photo_open_album);
        album.setOnClickListener(view -> showAlbum());
        ui.panel.addView(album);
        updateCount();
    }

    private File[] photos() {
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".jpg") && !name.endsWith(".pending.jpg"));
        return files == null ? new File[0] : files;
    }

    private void updateCount() {
        int count = photos().length;
        ui.reading.setText(count == 1 ? "1 fotografia" : count + " fotografias");
        ui.detail.setText(R.string.photo_private_storage);
    }

    private Uri uri(File file) {
        return FileProvider.getUriForFile(requireContext(), requireContext().getPackageName() + ".photos", file);
    }

    private void capture() {
        if (pending != null) return;
        try {
            if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException();
            File file = File.createTempFile("registro-", ".pending.jpg", directory);
            pending = file.getName();
            camera.launch(uri(file));
        } catch (IOException | ActivityNotFoundException | SecurityException e) {
            finishCapture(false);
            ui.detail.setText(R.string.photo_capture_failed);
        }
    }

    private void finishCapture(boolean success) {
        if (pending == null) return;
        File file = new File(directory, pending);
        pending = null;
        boolean saved = false;
        if (success) {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), bounds);
            saved = bounds.outWidth > 0 && file.renameTo(new File(directory, file.getName().replace(".pending.jpg", ".jpg")));
        }
        if (!saved) file.delete();
        if (ui != null) {
            updateCount();
            if (success && !saved) ui.detail.setText(R.string.photo_invalid_photo);
        }
    }

    private void showAlbum() {
        File[] files = photos();
        if (files.length == 0) {
            ui.detail.setText(R.string.photo_empty_album);
            return;
        }
        Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
        String[] labels = new String[files.length];
        DateFormat dates = DateFormat.getDateTimeInstance();
        for (int i = 0; i < labels.length; i++) labels[i] = dates.format(new Date(files[i].lastModified()));
        new AlertDialog.Builder(requireContext()).setTitle("Fotografias registradas")
                .setItems(labels, (dialog, index) -> openPhoto(files[index], labels[index])).show();
    }

    private void openPhoto(File file, String date) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), options);
        options.inJustDecodeBounds = false;
        options.inSampleSize = 1;
        while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 1600) {
            options.inSampleSize *= 2;
        }
        Bitmap preview = BitmapFactory.decodeFile(file.getPath(), options);
        if (preview == null) {
            ui.detail.setText(R.string.photo_open_failed);
            return;
        }
        try {
            ExifInterface exif = new ExifInterface(file.getPath());
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            Matrix rotation = new Matrix();
            switch (orientation) {
                case ExifInterface.ORIENTATION_FLIP_HORIZONTAL: rotation.setScale(-1, 1); break;
                case ExifInterface.ORIENTATION_FLIP_VERTICAL: rotation.setScale(1, -1); break;
                case ExifInterface.ORIENTATION_ROTATE_180: rotation.setRotate(180); break;
                case ExifInterface.ORIENTATION_ROTATE_90: rotation.setRotate(90); break;
                case ExifInterface.ORIENTATION_ROTATE_270: rotation.setRotate(270); break;
                case ExifInterface.ORIENTATION_TRANSPOSE: rotation.setRotate(90); rotation.postScale(-1, 1); break;
                case ExifInterface.ORIENTATION_TRANSVERSE: rotation.setRotate(270); rotation.postScale(-1, 1); break;
                default: break;
            }
            if (!rotation.isIdentity()) preview = Bitmap.createBitmap(preview, 0, 0,
                    preview.getWidth(), preview.getHeight(), rotation, true);
        } catch (IOException ignored) {
            // Some camera apps omit orientation metadata.
        }
        ImageView image = new ImageView(requireContext());
        image.setAdjustViewBounds(true);
        image.setImageBitmap(preview);
        image.setContentDescription(date);
        new AlertDialog.Builder(requireContext()).setTitle(date).setView(image)
                .setPositiveButton(android.R.string.ok, null).show();
    }
}
