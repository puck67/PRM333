package com.example.prm.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;

import com.example.prm.models.PartPhoto;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PhotoStorageManager {
    private static final String TAG = "PhotoStorageManager";
    private static final String PHOTO_DATA_FILE = "checklist_photos.json";
    private Context context;
    private Gson gson;
    
    public PhotoStorageManager(Context context) {
        this.context = context;
        this.gson = new Gson();
    }
    
    /**
     * Lưu ảnh và convert sang base64, lưu vào JSON
     */
    public void savePhoto(int bookingId, int partId, String photoPath, boolean isBefore) {
        try {
            // Load existing data
            Map<String, PartPhoto> photoMap = loadAllPhotos();
            
            // Get or create photo entry
            String key = getKey(bookingId, partId);
            PartPhoto photo = photoMap.get(key);
            if (photo == null) {
                photo = new PartPhoto(partId, bookingId);
            }
            
            // Convert image to base64
            String base64 = convertImageToBase64(photoPath);
            
            // Update photo data
            if (isBefore) {
                photo.setBeforePhotoPath(photoPath);
                photo.setBeforePhotoBase64(base64);
            } else {
                photo.setAfterPhotoPath(photoPath);
                photo.setAfterPhotoBase64(base64);
            }
            photo.setTimestamp(System.currentTimeMillis());
            
            // Save to map
            photoMap.put(key, photo);
            
            // Save to JSON file
            saveToJsonFile(photoMap);
            
            Log.d(TAG, "Photo saved: booking=" + bookingId + ", part=" + partId + ", before=" + isBefore);
        } catch (Exception e) {
            Log.e(TAG, "Error saving photo", e);
        }
    }
    
    /**
     * Load ảnh cho 1 part cụ thể
     */
    public PartPhoto getPhoto(int bookingId, int partId) {
        Map<String, PartPhoto> photoMap = loadAllPhotos();
        return photoMap.get(getKey(bookingId, partId));
    }
    
    /**
     * Load tất cả ảnh của 1 booking
     */
    public List<PartPhoto> getBookingPhotos(int bookingId) {
        Map<String, PartPhoto> photoMap = loadAllPhotos();
        List<PartPhoto> result = new ArrayList<>();
        
        for (PartPhoto photo : photoMap.values()) {
            if (photo.getBookingId() == bookingId) {
                result.add(photo);
            }
        }
        
        return result;
    }
    
    /**
     * Convert image file sang base64
     */
    private String convertImageToBase64(String imagePath) {
        try {
            File imageFile = new File(imagePath);
            if (!imageFile.exists()) {
                return null;
            }
            
            // Decode image
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
            if (bitmap == null) {
                return null;
            }
            
            // Compress to reduce size
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
            byte[] imageBytes = baos.toByteArray();
            
            // Convert to base64
            return Base64.encodeToString(imageBytes, Base64.DEFAULT);
        } catch (Exception e) {
            Log.e(TAG, "Error converting image to base64", e);
            return null;
        }
    }
    
    /**
     * Convert base64 sang Bitmap
     */
    public Bitmap base64ToBitmap(String base64) {
        try {
            byte[] decodedBytes = Base64.decode(base64, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        } catch (Exception e) {
            Log.e(TAG, "Error converting base64 to bitmap", e);
            return null;
        }
    }
    
    /**
     * Load tất cả photos từ JSON file
     */
    private Map<String, PartPhoto> loadAllPhotos() {
        File jsonFile = new File(context.getFilesDir(), PHOTO_DATA_FILE);
        
        if (!jsonFile.exists()) {
            return new HashMap<>();
        }
        
        try (FileReader reader = new FileReader(jsonFile)) {
            Type type = new TypeToken<Map<String, PartPhoto>>(){}.getType();
            Map<String, PartPhoto> data = gson.fromJson(reader, type);
            return data != null ? data : new HashMap<>();
        } catch (Exception e) {
            Log.e(TAG, "Error loading photos from JSON", e);
            return new HashMap<>();
        }
    }
    
    /**
     * Lưu photos vào JSON file
     */
    private void saveToJsonFile(Map<String, PartPhoto> photoMap) {
        File jsonFile = new File(context.getFilesDir(), PHOTO_DATA_FILE);
        
        try (FileWriter writer = new FileWriter(jsonFile)) {
            String json = gson.toJson(photoMap);
            writer.write(json);
            writer.flush();
            Log.d(TAG, "Photos saved to JSON: " + jsonFile.getAbsolutePath());
        } catch (IOException e) {
            Log.e(TAG, "Error saving to JSON file", e);
        }
    }
    
    /**
     * Generate unique key cho photo
     */
    private String getKey(int bookingId, int partId) {
        return bookingId + "_" + partId;
    }
    
    /**
     * Xóa ảnh của 1 part
     */
    public void deletePhoto(int bookingId, int partId) {
        Map<String, PartPhoto> photoMap = loadAllPhotos();
        photoMap.remove(getKey(bookingId, partId));
        saveToJsonFile(photoMap);
    }
    
    /**
     * Xóa tất cả ảnh của booking
     */
    public void deleteBookingPhotos(int bookingId) {
        Map<String, PartPhoto> photoMap = loadAllPhotos();
        List<String> keysToRemove = new ArrayList<>();
        
        for (Map.Entry<String, PartPhoto> entry : photoMap.entrySet()) {
            if (entry.getValue().getBookingId() == bookingId) {
                keysToRemove.add(entry.getKey());
            }
        }
        
        for (String key : keysToRemove) {
            photoMap.remove(key);
        }
        
        saveToJsonFile(photoMap);
    }
}
