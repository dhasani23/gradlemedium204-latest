package com.gradlemedium204.usermanagement.dto;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Data transfer object for user profile information.
 * This DTO is used to transfer user profile data between layers without exposing
 * the underlying domain objects.
 */
public class UserProfileDto {
    
    private LocalDate dateOfBirth;
    private String address;
    private String city;
    private String country;
    private String zipCode;
    private String profileImageUrl;
    private String bio;
    private String website;
    
    /**
     * Default constructor
     */
    public UserProfileDto() {
    }
    
    /**
     * Constructor with all fields
     * 
     * @param dateOfBirth The date of birth
     * @param address The address
     * @param city The city
     * @param country The country
     * @param zipCode The postal code
     * @param profileImageUrl The profile image URL
     * @param bio The biography
     * @param website The website URL
     */
    public UserProfileDto(LocalDate dateOfBirth, String address, String city, String country,
                         String zipCode, String profileImageUrl, String bio, String website) {
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.city = city;
        this.country = country;
        this.zipCode = zipCode;
        this.profileImageUrl = profileImageUrl;
        this.bio = bio;
        this.website = website;
    }
    
    /**
     * Get the date of birth
     * 
     * @return The date of birth
     */
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }
    
    /**
     * Set the date of birth
     * 
     * @param dateOfBirth The date of birth to set
     */
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    
    /**
     * Get the address
     * 
     * @return The address
     */
    public String getAddress() {
        return address;
    }
    
    /**
     * Set the address
     * 
     * @param address The address to set
     */
    public void setAddress(String address) {
        this.address = address;
    }
    
    /**
     * Get the city
     * 
     * @return The city
     */
    public String getCity() {
        return city;
    }
    
    /**
     * Set the city
     * 
     * @param city The city to set
     */
    public void setCity(String city) {
        this.city = city;
    }
    
    /**
     * Get the country
     * 
     * @return The country
     */
    public String getCountry() {
        return country;
    }
    
    /**
     * Set the country
     * 
     * @param country The country to set
     */
    public void setCountry(String country) {
        this.country = country;
    }
    
    /**
     * Get the zip code
     * 
     * @return The zip code
     */
    public String getZipCode() {
        return zipCode;
    }
    
    /**
     * Set the zip code
     * 
     * @param zipCode The zip code to set
     */
    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }
    
    /**
     * Get the profile image URL
     * 
     * @return The profile image URL
     */
    public String getProfileImageUrl() {
        return profileImageUrl;
    }
    
    /**
     * Set the profile image URL
     * 
     * @param profileImageUrl The profile image URL to set
     */
    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }
    
    /**
     * Get the biography
     * 
     * @return The biography
     */
    public String getBio() {
        return bio;
    }
    
    /**
     * Set the biography
     * 
     * @param bio The biography to set
     */
    public void setBio(String bio) {
        this.bio = bio;
    }
    
    /**
     * Get the website URL
     * 
     * @return The website URL
     */
    public String getWebsite() {
        return website;
    }
    
    /**
     * Set the website URL
     * 
     * @param website The website URL to set
     */
    public void setWebsite(String website) {
        this.website = website;
    }
    
    /**
     * Get the complete formatted address
     * 
     * @return The complete formatted address as a single string
     */
    public String getFullAddress() {
        StringBuilder fullAddress = new StringBuilder();
        
        if (address != null && !address.isEmpty()) {
            fullAddress.append(address);
        }
        
        if (city != null && !city.isEmpty()) {
            if (fullAddress.length() > 0) {
                fullAddress.append(", ");
            }
            fullAddress.append(city);
        }
        
        if (country != null && !country.isEmpty()) {
            if (fullAddress.length() > 0) {
                fullAddress.append(", ");
            }
            fullAddress.append(country);
        }
        
        if (zipCode != null && !zipCode.isEmpty()) {
            if (fullAddress.length() > 0) {
                fullAddress.append(" ");
            }
            fullAddress.append(zipCode);
        }
        
        return fullAddress.toString();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserProfileDto that = (UserProfileDto) o;
        return Objects.equals(dateOfBirth, that.dateOfBirth) &&
                Objects.equals(address, that.address) &&
                Objects.equals(city, that.city) &&
                Objects.equals(country, that.country) &&
                Objects.equals(zipCode, that.zipCode) &&
                Objects.equals(profileImageUrl, that.profileImageUrl) &&
                Objects.equals(bio, that.bio) &&
                Objects.equals(website, that.website);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(dateOfBirth, address, city, country, zipCode, profileImageUrl, bio, website);
    }
    
    @Override
    public String toString() {
        return "UserProfileDto{" +
                "dateOfBirth=" + dateOfBirth +
                ", address='" + address + '\'' +
                ", city='" + city + '\'' +
                ", country='" + country + '\'' +
                ", zipCode='" + zipCode + '\'' +
                ", profileImageUrl='" + profileImageUrl + '\'' +
                ", bio='" + bio + '\'' +
                ", website='" + website + '\'' +
                '}';
    }
    
    /**
     * Builder class for UserProfileDto
     */
    public static class Builder {
        private LocalDate dateOfBirth;
        private String address;
        private String city;
        private String country;
        private String zipCode;
        private String profileImageUrl;
        private String bio;
        private String website;
        
        public Builder dateOfBirth(LocalDate dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
            return this;
        }
        
        public Builder address(String address) {
            this.address = address;
            return this;
        }
        
        public Builder city(String city) {
            this.city = city;
            return this;
        }
        
        public Builder country(String country) {
            this.country = country;
            return this;
        }
        
        public Builder zipCode(String zipCode) {
            this.zipCode = zipCode;
            return this;
        }
        
        public Builder profileImageUrl(String profileImageUrl) {
            this.profileImageUrl = profileImageUrl;
            return this;
        }
        
        public Builder bio(String bio) {
            this.bio = bio;
            return this;
        }
        
        public Builder website(String website) {
            this.website = website;
            return this;
        }
        
        public UserProfileDto build() {
            return new UserProfileDto(dateOfBirth, address, city, country, zipCode, profileImageUrl, bio, website);
        }
    }
}