package com.example.pettrace.models;

public class Pet {

    private String petId;
    private String petName;
    private String breed;
    private String age;
    private String gender;
    private String imageUrl;
    private String status;
    private boolean favorite;

    // Required for Firebase
    public Pet() {
    }

    public Pet(String petId, String petName, String breed,
               String age, String gender,
               String imageUrl, String status,
               boolean favorite) {

        this.petId = petId;
        this.petName = petName;
        this.breed = breed;
        this.age = age;
        this.gender = gender;
        this.imageUrl = imageUrl;
        this.status = status;
        this.favorite = favorite;
    }

    // Getters

    public String getPetId() {
        return petId;
    }

    public String getPetName() {
        return petName;
    }

    public String getBreed() {
        return breed;
    }

    public String getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getStatus() {
        return status;
    }

    public boolean isFavorite() {
        return favorite;
    }

    // Setters

    public void setPetId(String petId) {
        this.petId = petId;
    }

    public void setPetName(String petName) {
        this.petName = petName;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }
}