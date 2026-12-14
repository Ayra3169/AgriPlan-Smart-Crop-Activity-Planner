
// GET WEBSITE ELEMENTS
const navButtons = document.querySelectorAll(".nav-btn");
const pages = document.querySelectorAll(".page");
const notice = document.getElementById("notice");


// NAVIGATION
navButtons.forEach(function(button) {

    button.addEventListener("click", function() {

        navButtons.forEach(function(btn) {
            btn.classList.remove("active");
        });

        pages.forEach(function(page) {
            page.classList.remove("active");
        });

        button.classList.add("active");

        const page = document.getElementById(
            button.getAttribute("data-page")
        );

        if (page) {
            page.classList.add("active");
        }

        if (button.getAttribute("data-page") === "reports") {
            loadReports();
        }
    });
});


// TODAY'S DATE
const todayDate = document.getElementById("todayDate");

function getTodayDate() {

    const today = new Date();

    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, "0");
    const day = String(today.getDate()).padStart(2, "0");

    return year + "-" + month + "-" + day;
}

if (todayDate) {

    todayDate.textContent = new Date().toLocaleDateString("en-IN", {
        day: "numeric",
        month: "short",
        year: "numeric"
    });
}


// NOTIFICATION
function showNotice(message) {

    if (!notice) {
        alert(message);
        return;
    }

    notice.textContent = message;
    notice.style.display = "block";

    setTimeout(function() {
        notice.style.display = "none";
    }, 3000);
}


// CREATE ELEMENT
function createElement(tag, className, text) {

    const element = document.createElement(tag);

    if (className) {
        element.className = className;
    }

    if (text !== undefined) {
        element.textContent = text;
    }

    return element;
}


// LOAD FARMS
async function loadFarms() {

    try {

        const response = await fetch("/api/farms");

        if (!response.ok) {
            throw new Error("Unable to load farms.");
        }

        const farms = await response.json();

        document.getElementById("totalFarms").textContent =
            farms.length;

        const farmList = document.getElementById("farmList");

        farmList.innerHTML = "";

        if (farms.length === 0) {

            farmList.appendChild(
                createElement("p", "empty", "No farms registered yet.")
            );

            return;
        }

        farms.forEach(function(farm) {

            const card = createElement("div", "record-card");

            const name = createElement("h3", "", farm.farmName);

            const details = createElement("div", "record-details");

            details.appendChild(
                createElement("p", "", "Farm ID: " + farm.farmId)
            );

            details.appendChild(
                createElement("p", "", "Area: " + farm.area + " acres")
            );

            card.appendChild(name);
            card.appendChild(details);

            farmList.appendChild(card);
        });

    } catch (error) {

        showNotice("Unable to load farm records.");
    }
}


// FARM FORM
const farmForm = document.getElementById("farmForm");

farmForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const farmId = document.getElementById("farmId").value;
    const farmName = document.getElementById("farmName").value.trim();

    const area = Number(
        document.getElementById("farmArea").value
    );

    if (!farmId || !farmName || !Number.isFinite(area) || area <= 0) {

        showNotice("Please enter valid farm details.");
        return;
    }

    const formData = new URLSearchParams();

    formData.append("farmId", farmId);
    formData.append("farmName", farmName);
    formData.append("farmArea", area);

    try {

        const response = await fetch("/api/farms", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: formData
        });

        const message = await response.text();

        showNotice(message);

        if (response.ok) {

            this.reset();

            await loadFarms();
        }

    } catch (error) {

        showNotice("Unable to connect to Java server.");
    }
});


// LOAD CROPS
async function loadCrops() {

    try {

        const response = await fetch("/api/crops");

        if (!response.ok) {
            throw new Error("Unable to load crops.");
        }

        const crops = await response.json();

        document.getElementById("totalCrops").textContent =
            crops.length;

        const cropList = document.getElementById("cropList");

        cropList.innerHTML = "";

        if (crops.length === 0) {

            cropList.appendChild(
                createElement("p", "empty", "No crops registered yet.")
            );

            return;
        }

        crops.forEach(function(crop) {

            const card = createElement("div", "record-card");

            const name = createElement("h3", "", crop.cropName);

            const details = createElement("div", "record-details");

            details.appendChild(
                createElement("p", "", "Crop ID: " + crop.cropId)
            );

            details.appendChild(
                createElement("p", "", "Farm ID: " + crop.farmId)
            );

            details.appendChild(
                createElement("p", "", "Field Area: " + crop.fieldArea + " acres")
            );

            details.appendChild(
                createElement(
                    "p",
                    "",
                    "Sowing: " + crop.sowingDate
                )
            );

            details.appendChild(
                createElement(
                    "p",
                    "",
                    "Harvest: " + crop.harvestDate
                )
            );

            card.appendChild(name);
            card.appendChild(details);

            cropList.appendChild(card);
        });

    } catch (error) {

        showNotice("Unable to load crop records.");
    }
}


// CROP FORM
const cropForm = document.getElementById("cropForm");

cropForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const cropId = document.getElementById("cropId").value;
    const farmId = document.getElementById("cropFarmId").value;

    const cropName = document.getElementById("cropName").value.trim();

    const area = Number(
        document.getElementById("fieldArea").value
    );

    const sowing = document.getElementById("sowingDate").value;
    const harvest = document.getElementById("harvestDate").value;

    if (!cropId || !farmId || !cropName ||
        !sowing || !harvest ||
        !Number.isFinite(area) || area <= 0) {

        showNotice("Please enter all valid crop details.");
        return;
    }

    if (harvest <= sowing) {

        showNotice("Harvest date must be after sowing date.");
        return;
    }

    const formData = new URLSearchParams();

    formData.append("cropId", cropId);
    formData.append("cropFarmId", farmId);
    formData.append("cropName", cropName);
    formData.append("fieldArea", area);
    formData.append("sowingDate", sowing);
    formData.append("harvestDate", harvest);

    try {

        const response = await fetch("/api/crops", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: formData
        });

        const message = await response.text();

        showNotice(message);

        if (response.ok) {

            this.reset();

            await loadCrops();
        }

    } catch (error) {

        showNotice("Unable to connect to Java server.");
    }
});


// DISPLAY UPCOMING ACTIVITIES
function displayUpcomingActivities(activities) {

    const upcomingArea = document.getElementById("upcomingActivities");

    if (!upcomingArea) {
        return;
    }

    upcomingArea.innerHTML = "";

    if (activities.length === 0) {

        upcomingArea.appendChild(
            createElement("p", "empty", "No upcoming activities.")
        );

        return;
    }

    activities.forEach(function(activity) {

        const card = createElement("div", "activity-card");

        const top = createElement("div", "activity-card-top");

        const name = createElement("h3", "", activity.activityName);

        const label = createElement("span", "activity-label", "Upcoming");

        top.appendChild(name);
        top.appendChild(label);

        const details = createElement("div", "activity-details");

        details.appendChild(
            createElement("p", "", "Crop ID: " + activity.cropId)
        );

        details.appendChild(
            createElement("p", "", "Due Date: " + activity.dueDate)
        );

        details.appendChild(
            createElement("p", "", "Worker: " + activity.workerName)
        );

        card.appendChild(top);
        card.appendChild(details);

        upcomingArea.appendChild(card);
    });
}


// LOAD ACTIVITIES
const activityList = document.getElementById("activityList");

async function loadActivities() {

    try {

        const response = await fetch("/api/activities");

        if (!response.ok) {
            throw new Error("Unable to load activities.");
        }

        const activities = await response.json();

        activityList.innerHTML = "";

        let pending = 0;
        let completed = 0;
        let overdue = 0;

        const upcoming = [];

        const today = getTodayDate();

        if (activities.length === 0) {

            activityList.appendChild(
                createElement("p", "empty", "No activities added yet.")
            );
        }

        activities.forEach(function(activity) {

            const card = createElement("div", "activity-card");

            const top = createElement("div", "activity-card-top");

            const name = createElement("h3", "", activity.activityName);

            const isCompleted = activity.status === "Completed";

            const isOverdue =
                !isCompleted && activity.dueDate < today;

            let statusText = "Pending";
            let statusClass = "pending-label";

            if (isCompleted) {

                statusText = "Completed";
                statusClass = "completed-label";

                completed++;

            } else {

                pending++;
            }

            if (isOverdue) {

                statusText = "Overdue";
                statusClass = "overdue-label";

                overdue++;

            } else if (!isCompleted) {

                upcoming.push(activity);
            }

            const label = createElement("span", statusClass, statusText);

            top.appendChild(name);
            top.appendChild(label);

            const details = createElement("div", "activity-details");

            details.appendChild(
                createElement("p", "", "Activity ID: " + activity.activityId)
            );

            details.appendChild(
                createElement("p", "", "Crop ID: " + activity.cropId)
            );

            details.appendChild(
                createElement("p", "", "Due Date: " + activity.dueDate)
            );

            details.appendChild(
                createElement("p", "", "Worker: " + activity.workerName)
            );

            details.appendChild(
                createElement("p", "", "Cost: ₹" + activity.cost)
            );

            card.appendChild(top);
            card.appendChild(details);

            if (!isCompleted) {

                const completeButton = createElement(
                    "button",
                    "complete-btn",
                    "Mark as Completed"
                );

                completeButton.addEventListener("click", function() {
                    completeActivity(activity.activityId);
                });

                card.appendChild(completeButton);
            }

            activityList.appendChild(card);
        });


        // UPDATE DASHBOARD COUNTS

        document.getElementById("pendingTasks").textContent = pending;

        document.getElementById("completedTasks").textContent = completed;

        document.getElementById("overdueTasks").textContent = overdue;


        // SORT UPCOMING ACTIVITIES

        upcoming.sort(function(a, b) {
            return a.dueDate.localeCompare(b.dueDate);
        });

        displayUpcomingActivities(upcoming);

    } catch (error) {

        showNotice("Unable to load activity records.");
    }
}


// ACTIVITY FORM
const activityForm = document.getElementById("activityForm");

activityForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const activityId = document.getElementById("activityId").value;

    const cropId = document.getElementById("activityCropId").value;

    const activityName = document.getElementById("activityName").value;

    const dueDate = document.getElementById("dueDate").value;

    const workerName = document.getElementById("workerName").value.trim();

    const cost = Number(
        document.getElementById("activityCost").value
    );

    if (!activityId || !cropId || !activityName ||
        !dueDate || !workerName ||
        !Number.isFinite(cost) || cost < 0) {

        showNotice("Please enter all valid activity details.");
        return;
    }

    const formData = new URLSearchParams();

    formData.append("activityId", activityId);
    formData.append("activityCropId", cropId);
    formData.append("activityName", activityName);
    formData.append("dueDate", dueDate);
    formData.append("workerName", workerName);
    formData.append("activityCost", cost);

    try {

        const response = await fetch("/api/activities", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: formData
        });

        const message = await response.text();

        showNotice(message);

        if (response.ok) {

            this.reset();

            await loadActivities();
        }

    } catch (error) {

        showNotice("Unable to connect to Java server.");
    }
});


// MARK ACTIVITY AS COMPLETED
async function completeActivity(id) {

    const formData = new URLSearchParams();

    formData.append("activityId", id);

    try {

        const response = await fetch(
            "/api/activities/complete",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded"
                },
                body: formData
            }
        );

        const message = await response.text();

        showNotice(message);

        if (response.ok) {
            await loadActivities();
        }

    } catch (error) {

        showNotice("Unable to update activity.");
    }
}


// REPORT ELEMENTS
const reportsPage = document.getElementById("reports");

let reportsContent = document.getElementById("reportsContent");

if (reportsPage && !reportsContent) {

    reportsContent = createElement("div", "", "");

    reportsContent.id = "reportsContent";

    reportsPage.appendChild(reportsContent);
}


// REPORT HEADING
function createReportHeading(text) {

    return createElement("h2", "report-heading", text);
}


// REPORT TEXT
function createReportText(text) {

    return createElement("p", "report-text", text);
}


// REPORT SUMMARY CARD
function createReportCard(title, value) {

    const card = createElement("div", "report-stat");

    card.appendChild(
        createElement("h3", "", title)
    );

    card.appendChild(
        createElement("p", "report-stat-value", value)
    );

    return card;
}


// DISPLAY ACTIVITY REPORT
function displayActivityReport(title, activities, emptyMessage) {

    const section = createElement("div", "report-section");

    section.appendChild(createReportHeading(title));

    if (activities.length === 0) {

        section.appendChild(
            createElement("p", "empty", emptyMessage)
        );

        return section;
    }

    activities.forEach(function(activity) {

        const card = createElement("div", "report-activity-card");

        card.appendChild(
            createElement("h3", "", activity.activityName)
        );

        card.appendChild(
            createReportText("Crop ID: " + activity.cropId)
        );

        card.appendChild(
            createReportText("Due Date: " + activity.dueDate)
        );

        card.appendChild(
            createReportText("Worker: " + activity.workerName)
        );

        card.appendChild(
            createReportText("Cost: ₹" + activity.cost)
        );

        section.appendChild(card);
    });

    return section;
}


// DISPLAY FIELD-WISE COST REPORT
function displayFieldCostReport(fields) {

    const section = createElement("div", "report-section");

    section.appendChild(
        createReportHeading("Field-wise Farming Cost")
    );

    if (fields.length === 0) {

        section.appendChild(
            createElement("p", "empty", "No field cost records available.")
        );

        return section;
    }

    const tableWrapper = createElement("div", "table-wrapper");

    const table = document.createElement("table");

    const header = document.createElement("tr");

    const headings = [
        "Farm ID",
        "Crop ID",
        "Crop Name",
        "Field Area",
        "Total Cost"
    ];

    headings.forEach(function(text) {

        const th = document.createElement("th");

        th.textContent = text;

        header.appendChild(th);
    });

    table.appendChild(header);

    fields.forEach(function(field) {

        const row = document.createElement("tr");

        const values = [
            field.farmId,
            field.cropId,
            field.cropName,
            field.fieldArea + " acres",
            "₹" + field.totalCost
        ];

        values.forEach(function(value) {

            const cell = document.createElement("td");

            cell.textContent = value;

            row.appendChild(cell);
        });

        table.appendChild(row);
    });

    tableWrapper.appendChild(table);

    section.appendChild(tableWrapper);

    return section;
}


// LOAD REPORTS
async function loadReports() {

    if (!reportsContent) {
        return;
    }

    try {

        const response = await fetch("/api/reports");

        if (!response.ok) {
            throw new Error("Unable to load reports.");
        }

        const report = await response.json();

        reportsContent.innerHTML = "";

        // REPORT TITLE

        reportsContent.appendChild(
            createReportHeading("Farm Reports and Analysis")
        );


        // SUMMARY CARDS

        const summary = createElement("div", "report-summary");

        summary.appendChild(
            createReportCard(
                "Total Farming Cost",
                "₹" + report.totalCost
            )
        );

        summary.appendChild(
            createReportCard(
                "Completed Activities",
                report.completedCount
            )
        );

        summary.appendChild(
            createReportCard(
                "Upcoming Activities",
                report.upcomingActivities.length
            )
        );

        summary.appendChild(
            createReportCard(
                "Overdue Activities",
                report.overdueActivities.length
            )
        );

        reportsContent.appendChild(summary);


        // CROP-WISE PROGRESS

        const cropSection = createElement("div", "report-section");

        cropSection.appendChild(
            createReportHeading("Crop-wise Progress")
        );

        if (report.cropReports.length === 0) {

            cropSection.appendChild(
                createElement("p", "empty", "No crop reports available.")
            );

        } else {

            report.cropReports.forEach(function(crop) {

                const card = createElement("div", "crop-report-card");

                card.appendChild(
                    createElement("h3", "", crop.cropName)
                );

                card.appendChild(
                    createReportText("Crop ID: " + crop.cropId)
                );

                card.appendChild(
                    createReportText(
                        "Field Area: " + crop.fieldArea + " acres"
                    )
                );

                card.appendChild(
                    createReportText(
                        "Completed Activities: " +
                        crop.completedActivities +
                        " / " + crop.totalActivities
                    )
                );

                const progress = Number(crop.progress) || 0;

                card.appendChild(
                    createReportText(
                        "Progress: " + progress.toFixed(2) + "%"
                    )
                );

                const progressBar = createElement("div", "progress-track");

                const progressFill = createElement("div", "progress-fill");

                progressFill.style.width =
                    Math.max(0, Math.min(progress, 100)) + "%";

                progressBar.appendChild(progressFill);

                card.appendChild(progressBar);

                card.appendChild(
                    createReportText("Total Cost: ₹" + crop.totalCost)
                );

                cropSection.appendChild(card);
            });
        }

        reportsContent.appendChild(cropSection);


        // FIELD-WISE COST

        reportsContent.appendChild(
            displayFieldCostReport(report.fieldCostReports || [])
        );


        // UPCOMING ACTIVITIES

        reportsContent.appendChild(
            displayActivityReport(
                "Upcoming Activities",
                report.upcomingActivities,
                "No upcoming activities."
            )
        );


        // OVERDUE ACTIVITIES

        reportsContent.appendChild(
            displayActivityReport(
                "Overdue Activities",
                report.overdueActivities,
                "No overdue activities."
            )
        );

    } catch (error) {

        showNotice("Unable to load reports. Please check the server.");
    }
}


// LOAD ALL RECORDS WHEN WEBSITE OPENS

loadFarms();
loadCrops();
loadActivities();
