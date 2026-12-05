package com.project.customerservice.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
public class CustomerDTO {
	 @NotBlank(message = "Name is required")
	private String name;
	@Min(value=0000000000L)
	@Max(value=9999999999L)
    private long phone;
    @Email(message = "@gmail.com is missing")
    private String email;
    @Min(value = 18, message = "Minimum age is 18")
    @Max(value = 70, message = "Maximum age is 70")
    private int age;

    private String gender;

    // Getters and Setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getPhone() {
        return phone;
    }

    public void setPhone(long phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

}
