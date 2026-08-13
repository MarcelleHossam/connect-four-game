package com.connectfour.util;

import java.io.*;

public abstract class BaseManager<T> {    
    protected T data;
    private final String managerName;
    private final String filename;
    
    
 public BaseManager(String managerName, String filename) {
        this.managerName = managerName;
        this.filename = filename;
        System.out.println("\n=== " + managerName + " Initialization ===");
    }
    
   
    @SuppressWarnings("unchecked")
    public void loadFromFile(T defaultData) {
        File file = new File(filename);
        
        System.out.println("[" + managerName + "] Looking for file: " + file.getAbsolutePath());
        System.out.println("[" + managerName + "] File exists: " + file.exists());
        System.out.println("[" + managerName + "] File size: " + file.length() + " bytes");
        
        if (!file.exists()) {
            System.out.println("[" + managerName + "] ✗ File NOT FOUND. Creating new file with default data...");
            data = defaultData;
            saveToFile();
            return;
        }
        
        // Check if file is empty
        if (file.length() == 0) {
            System.out.println("[" + managerName + "] ⚠ File exists but is EMPTY. Initializing with default data...");
            data = defaultData;
            saveToFile();
            return;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            System.out.println("[" + managerName + "] Attempting to deserialize file...");
            data = (T) ois.readObject();
            System.out.println("[" + managerName + "] ✓ Successfully loaded " + getCount() + " items");
            
            // Extra debug: print data type
            System.out.println("[" + managerName + "] Data type: " + (data != null ? data.getClass().getSimpleName() : "NULL"));
            
        } catch (EOFException e) {
            System.out.println("[" + managerName + "] ⚠ EOFException - File may be corrupted or empty!");
            System.out.println("[" + managerName + "] Stack trace:");
            e.printStackTrace();
            data = defaultData;
            saveToFile();
        } catch (IOException e) {
            System.out.println("[" + managerName + "] ✗ IOException loading from " + filename);
            System.out.println("[" + managerName + "] Error: " + e.getMessage());
            System.out.println("[" + managerName + "] Stack trace:");
            e.printStackTrace();
            data = defaultData;
            saveToFile();
        } catch (ClassNotFoundException e) {
            System.out.println("[" + managerName + "] ✗ ClassNotFoundException - Serialization issue!");
            System.out.println("[" + managerName + "] Error: " + e.getMessage());
            System.out.println("[" + managerName + "] Stack trace:");
            e.printStackTrace();
            data = defaultData;
            saveToFile();
        } catch (Exception e) {
            System.out.println("[" + managerName + "] ✗ Unexpected error: " + e.getClass().getName());
            System.out.println("[" + managerName + "] Error: " + e.getMessage());
            System.out.println("[" + managerName + "] Stack trace:");
            e.printStackTrace();
            data = defaultData;
            saveToFile();
        }
    }
    
    /**
     * Save data to file
     */
    public void saveToFile() {
        if (data == null) {
            System.out.println("[" + managerName + "] ✗ Cannot save - data is NULL!");
            return;
        }
        
        System.out.println("[" + managerName + "] Attempting to save " + getCount() + " items...");
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(data);
            File file = new File(filename);
            System.out.println("[" + managerName + "] ✓ Saved successfully to: " + file.getAbsolutePath());
            System.out.println("[" + managerName + "] New file size: " + file.length() + " bytes");
            
            // Verify file was actually written
            if (file.length() == 0) {
                System.out.println("[" + managerName + "] ⚠ WARNING: File saved but size is 0 bytes!");
            }
        } catch (IOException e) {
            System.out.println("[" + managerName + "] ✗ IOException saving to " + filename);
            System.out.println("[" + managerName + "] Error: " + e.getMessage());
            System.out.println("[" + managerName + "] Stack trace:");
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("[" + managerName + "] ✗ Unexpected error while saving: " + e.getClass().getName());
            System.out.println("[" + managerName + "] Error: " + e.getMessage());
            System.out.println("[" + managerName + "] Stack trace:");
            e.printStackTrace();
        }
    }
    
   
    public T getData() {
        return data;
    }
    
    
    public abstract boolean isEmpty();
    
  
    public abstract int getCount();
    
    
    public String getFilePath() {
        return new File(filename).getAbsolutePath();
    }
    
   
    public String getFilename() {
        return filename;
    }
}