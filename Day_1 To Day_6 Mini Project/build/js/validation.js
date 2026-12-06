$(document).ready(function () {
    $(".alert").delay(4000).fadeOut("slow");

    $("#registerForm").on("submit", function (e) {
        let name = $("#name").val().trim();
        let email = $("#email").val().trim();
        let password = $("#password").val();
        let mobile = $("#mobile").val().trim();
        let emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        let mobileRegex = /^\d{10}$/;

        $("#clientError").hide().text("");

        if (name.length < 2) {
            $("#clientError").text("Name must be at least 2 characters.").fadeIn();
            e.preventDefault();
        } else if (!emailRegex.test(email)) {
            $("#clientError").text("Enter a valid email address.").fadeIn();
            e.preventDefault();
        } else if (password.length < 6) {
            $("#clientError").text("Password must be at least 6 characters.").fadeIn();
            e.preventDefault();
        } else if (!mobileRegex.test(mobile)) {
            $("#clientError").text("Mobile number must be exactly 10 digits.").fadeIn();
            e.preventDefault();
        }
    });

    $("#loginForm").on("submit", function (e) {
        let email = $("#email").val().trim();
        let password = $("#password").val();
        $("#clientError").hide().text("");

        if (!email || !password) {
            $("#clientError").text("Both email and password are required.").fadeIn();
            e.preventDefault();
        }
    });

    $(".check-seats-btn").on("click", function () {
        let btn = $(this);
        let courseId = btn.data("id");
        let seatCell = $("#seats-" + courseId);

        btn.prop("disabled", true).text("Checking...");
        $.ajax({
            url: "seatCheck",
            type: "GET",
            data: { courseId: courseId },
            dataType: "json",
            success: function (data) {
                if (data.availableSeats !== undefined) {
                    seatCell.fadeOut(150, function () {
                        $(this).text(data.availableSeats + " / " + data.totalSeats).fadeIn(150);
                    });
                }
            },
            error: function () {
                alert("Unable to check live seats right now.");
            },
            complete: function () {
                btn.prop("disabled", false).text("Refresh Seats");
            }
        });
    });
});