package com.gradlemedium204.usermanagement.model;

import java.time.LocalDate;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

/**
 * Entity containing detailed user profile information and preferences.
 * This class extends the basic User entity with additional personal information
 * such as date of birth, address details, and social media profiles.
 */
@Entity
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(length = 255)
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String country;

    @Column(name = "zip_code", length = 20)
    private String zipCode;

    @Column(name = "profile_image_url", length = 500)
    private String profileImageUrl;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(length = 255)
    private String website;

    /**
     * Default constructor required by JPA
     */
    public UserProfile() {
        // Required by JPA
    }

    /**
     * Creates a user profile with associated user
     *
     * @param user The user this profile belongs to
     */
    public UserProfile(User user) {
        this.user = user;
    }

    /**
     * Creates a user profile with detailed information
     *
     * @param user The user this profile belongs to
     * @param dateOfBirth User's date of birth
     * @param address User's street address
     * @param city User's city
     * @param country User's country
     * @param zipCode User's postal/zip code
     */
    public UserProfile(User user, LocalDate dateOfBirth, String address, String city, 
                      String country, String zipCode) {
        this.user = user;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.city = city;
        this.country = country;
        this.zipCode = zipCode;
    }

    /**
     * Get the profile ID
     * 
     * @return The unique identifier for this profile
     */
    public Long getId() {
        return id;
    }

    /**
     * Set the profile ID
     * 
     * @param id The unique identifier to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get the associated user
     * 
     * @return The user this profile belongs to
     */
    public User getUser() {
        return user;
    }

    /**
     * Set the associated user
     * 
     * @param user The user to associate with this profile
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Get the date of birth
     * 
     * @return The user's date of birth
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
     * @return The user's street address
     */
    public String getAddress() {
        return address;
    }

    /**
     * Set the address
     * 
     * @param address The street address to set
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * Get the city
     * 
     * @return The user's city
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
     * @return The user's country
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
     * Get the zip/postal code
     * 
     * @return The user's zip/postal code
     */
    public String getZipCode() {
        return zipCode;
    }

    /**
     * Set the zip/postal code
     * 
     * @param zipCode The zip/postal code to set
     */
    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    /**
     * Get the profile image URL
     * 
     * @return URL to the user's profile image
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
     * Get the biographical information
     * 
     * @return The user's bio
     */
    public String getBio() {
        return bio;
    }

    /**
     * Set the biographical information
     * 
     * @param bio The bio to set
     */
    public void setBio(String bio) {
        this.bio = bio;
    }

    /**
     * Get the website URL
     * 
     * @return The user's website URL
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
     * @return A string containing the complete address with line breaks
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
        
        if (zipCode != null && !zipCode.isEmpty()) {
            if (city != null && !city.isEmpty()) {
                fullAddress.append(" ");
            } else if (fullAddress.length() > 0) {
                fullAddress.append(", ");
            }
            fullAddress.append(zipCode);
        }
        
        if (country != null && !country.isEmpty()) {
            if (fullAddress.length() > 0) {
                fullAddress.append(", ");
            }
            fullAddress.append(country);
        }
        
        return fullAddress.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        UserProfile profile = (UserProfile) o;
        
        return id != null && id.equals(profile.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "UserProfile{" +
                "id=" + id +
                ", userId=" + (user != null ? user.getId() : null) +
                ", city='" + city + '\'' +
                ", country='" + country + '\'' +
                '}';
    }
}