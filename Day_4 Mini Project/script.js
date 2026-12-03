$(function () {
    // Helper function to update counter and empty state visibility
    function updateDashboardStats() {
        let count = $("#studentList li").length;
        $("#studentCount").text(count);

        if (count === 0) {
            $("#emptyState").fadeIn(200);
        } else {
            $("#emptyState").hide();
        }
    }

    // Helper function to show styled feedback messages
    function showFeedback(text, isSuccess) {
        $("#message")
            .stop(true, true)
            .css("color", isSuccess ? "#16a34a" : "#dc2626")
            .text(text)
            .fadeIn(200);
    }

    // Reusable function to dynamically create and append a student card
    function addStudentRecord(name, email, course) {
        let li = $("<li>").addClass("student-item").hide();

        // Left side: Student Info (using .text() safely to prevent XSS)
        let infoDiv = $("<div>").addClass("student-info");
        let nameEl = $("<strong>").text(name);
        let tagEl = $("<span>").addClass("track-tag").text(course);
        nameEl.append(tagEl);

        let emailEl = $("<span>").text(email);
        infoDiv.append(nameEl, emailEl);

        // Right side: Action Buttons
        let actionsDiv = $("<div>").addClass("item-actions");
        let highlightBtn = $("<button>")
            .attr("type", "button")
            .addClass("btn btn-highlight")
            .text("Star");

        let deleteBtn = $("<button>")
            .attr("type", "button")
            .addClass("btn btn-delete")
            .text("Delete");

        actionsDiv.append(highlightBtn, deleteBtn);
        li.append(infoDiv, actionsDiv);

        // Append to list with fadeIn effect
        $("#studentList").append(li);
        li.fadeIn(300);
        updateDashboardStats();
    }

    // 1. FORM SUBMISSION & VALIDATION (Events + Selectors)
    $("#studentForm").submit(function (e) {
        e.preventDefault();

        let name = $("#name").val().trim();
        let email = $("#email").val().trim();
        let course = $("#course").val();
        let emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

        if (name === "") {
            showFeedback("Please enter the student's name.", false);
            $("#name").focus();
            return;
        }
        if (!emailPattern.test(email)) {
            showFeedback("Please enter a valid email address.", false);
            $("#email").focus();
            return;
        }
        if (course === "") {
            showFeedback("Please select a course track.", false);
            $("#course").focus();
            return;
        }

        addStudentRecord(name, email, course);
        showFeedback("Student added successfully!", true);
        $("#studentForm")[0].reset();
    });

    // 2. EVENT DELEGATION & DOM TRAVERSING (Delete & Highlight)
    // Delete button using closest() and fadeOut()
    $("#studentList").on("click", ".btn-delete", function () {
        $(this).closest("li").fadeOut(350, function () {
            $(this).remove();
            updateDashboardStats();
            showFeedback("Student record removed.", true);
        });
    });

    // Star/Highlight button using closest() and siblings()
    $("#studentList").on("click", ".btn-highlight", function () {
        let currentItem = $(this).closest("li");
        currentItem.toggleClass("highlight");
        // Remove highlight from all sibling items
        currentItem.siblings().removeClass("highlight");
    });

    // 3. EFFECTS: Slide Toggle the Student List
    $("#toggleListBtn").click(function () {
        $("#studentList").slideToggle(400);
    });

    // 4. KEYUP EVENT: Live Search Filtering using DOM Traversing
    $("#searchInput").keyup(function () {
        let query = $(this).val().toLowerCase().trim();

        $("#studentList li").each(function () {
            let rowText = $(this).find(".student-info").text().toLowerCase();
            if (rowText.indexOf(query) > -1) {
                $(this).show();
            } else {
                $(this).hide();
            }
        });
    });

    // 5. jQuery AJAX: Load Sample Students from REST API
    $("#loadSampleBtn").click(function () {
        let btn = $(this);
        btn.prop("disabled", true).text("Loading...");

        $.get("https://jsonplaceholder.typicode.com/users?_limit=3", function (users) {
            users.forEach(function (user) {
                addStudentRecord(user.name, user.email.toLowerCase(), "Java Full Stack");
            });
            showFeedback("Loaded 3 sample students via jQuery AJAX!", true);
        })
        .fail(function () {
            showFeedback("AJAX Error: Could not fetch sample data.", false);
        })
        .always(function () {
            btn.prop("disabled", false).text("Load API Students (AJAX)");
        });
    });
});