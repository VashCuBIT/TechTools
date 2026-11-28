package com.techtools.app.ui.tools;

import com.techtools.app.R;

import android.content.ActivityNotFoundException;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.util.LruCache;
import com.techtools.app.databinding.PhotoRowBinding;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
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
    private final Handler main = new Handler(Looper.getMainLooper());
    private final LruCache<File, Bitmap> thumbs = new LruCache<>(24);
    private ExecutorService images;
    private int previewRequest;
    private PhotoRowBinding recent;
    private MaterialButton album;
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
        images = Executors.newFixedThreadPool(2);
        recent = PhotoRowBinding.inflate(getLayoutInflater(), ui.panel, true);
        recent.getRoot().setFocusable(true);
        album = new MaterialButton(requireContext());
        album.setText(R.string.photo_open_album);
        album.setOnClickListener(view -> showAlbum());
        ui.panel.addView(album);
        updateCount();
    }

    private File[] photos() {
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".jpg") && !name.endsWith(".pending.jpg"));
        if (files == null) return new File[0];
        Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed().thenComparing(File::getName));
        return files;
    }

    private void updateCount() {
        File[] files = photos();
        int count = files.length;
        album.setEnabled(count > 0);
        recent.getRoot().setVisibility(count == 0 ? View.GONE : View.VISIBLE);
        if (count > 0) {
            bindRow(recent, files[0]);
            recent.getRoot().setOnClickListener(v -> openPhoto(files[0], date(files[0])));
        }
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
        BaseAdapter adapter = new BaseAdapter() {
            @Override public int getCount() { return files.length; }
            @Override public File getItem(int position) { return files[position]; }
            @Override public long getItemId(int position) { return position; }
            @Override public View getView(int position, View convert, ViewGroup parent) {
                PhotoRowBinding row = convert == null
                        ? PhotoRowBinding.inflate(getLayoutInflater(), parent, false) : PhotoRowBinding.bind(convert);
                bindRow(row, files[position]);
                return row.getRoot();
            }
        };
        new AlertDialog.Builder(requireContext()).setTitle("Fotografias registradas")
                .setAdapter(adapter, (dialog, index) -> openPhoto(files[index], date(files[index]))).show();
    }

    private String date(File file) {
        return DateFormat.getDateTimeInstance().format(new Date(file.lastModified()));
    }

    private void bindRow(PhotoRowBinding row, File file) {
        row.date.setText(date(file));
        if (file.equals(row.thumb.getTag())) return;
        row.thumb.setTag(file);
        Bitmap cached = thumbs.get(file);
        if (cached != null) { row.thumb.setImageBitmap(cached); return; }
        row.thumb.setImageResource(R.drawable.ic_tool_camera);
        ExecutorService owner = images;
        owner.execute(() -> {
            Bitmap bitmap = PhotoDecoder.read(file, 256);
            main.post(() -> {
                if (owner != images || bitmap == null) return;
                thumbs.put(file, bitmap);
                if (file.equals(row.thumb.getTag())) row.thumb.setImageBitmap(bitmap);
            });
        });
    }

    @Override public void onDestroyView() {
        previewRequest++;
        images.shutdownNow();
        images = null;
        recent = null;
        album = null;
        thumbs.evictAll();
        super.onDestroyView();
    }

    private void openPhoto(File file, String date) {
        int request = ++previewRequest;
        setLoading(R.string.photo_opening);
        images.execute(() -> {
            Bitmap preview = PhotoDecoder.read(file, 1600);
            main.post(() -> {
                if (request != previewRequest || ui == null) return;
                setLoading(0);
                if (preview == null) { ui.detail.setText(R.string.photo_open_failed); return; }
                displayPreview(preview, date);
            });
        });
    }

    private void displayPreview(Bitmap preview, String date) {
        ImageView image = new ImageView(requireContext());
        image.setAdjustViewBounds(true);
        image.setImageBitmap(preview);
        image.setContentDescription(date);
        new AlertDialog.Builder(requireContext()).setTitle(date).setView(image)
                .setPositiveButton(android.R.string.ok, null).show();
    }
}
