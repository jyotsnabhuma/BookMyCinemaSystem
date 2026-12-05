
const customerForm = document.getElementById("customerForm");

customerForm.addEventListener("submit", async function(event) {

    // Prevent the browser from refreshing the page
    event.preventDefault();

    const message = document.getElementById("message");
    const submitBtn = document.getElementById("submitBtn");

    // Capture values from HTML inputs
    const customerData = {
        name: document.getElementById("name").value.trim(),
        email: document.getElementById("email").value.trim(),
        phone: Number(document.getElementById("phone").value),
        age: Number(document.getElementById("age").value),
        gender: document.getElementById("gender").value
    };

    // Validate phone number
    if (!/^\d{10}$/.test(String(customerData.phone))) {
        message.style.color = "red";
        message.textContent = "Enter a valid 10-digit phone number";
        return;
    }

    try {
        submitBtn.disabled = true;
        submitBtn.textContent = "Creating Account...";

        // Send POST request to Spring Boot
        const response = await fetch(
            "https://bookmycinemasystem.onrender.com/customer/cretaeCustomer",
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(customerData)
            }
        );

        const result = await response.json();
        console.log("HTTP STATUS:", response.status);
        console.log("RESPONSE OK:", response.ok);
        console.log("BACKEND DATA:", result);

        if (!response.ok) {
            throw new Error(
                result.message || "Unable to create customer account"
            );
        }

        message.style.color = "green";
        message.textContent = "Account created successfully!";

        console.log("Backend Response:", result);

        customerForm.reset();

    } catch (error) {

        message.style.color = "red";
        message.textContent = error.message;

        console.error("Error:", error);

    } finally {

        submitBtn.disabled = false;
        submitBtn.textContent = "Create Account";
    }

});
