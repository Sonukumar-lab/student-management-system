function loadStudents() {
    fetch("StudentServlet?action=list")
        .then(response => response.json())
        .then(data => {
            let tableBody = document.getElementById("studentTableBody");
            tableBody.innerHTML = "";
            let count = 1;

            data.forEach(student => {
                let row = `
                    <tr>
                        <td>${count++}</td>
                        <td>${student.name}</td>
                        <td>${student.rollNo}</td>
                        <td>
                            <button class="btn-edit" onclick="editStudent('${student.rollNo}', '${student.name}')">Edit</button>
                            <button class="btn-delete" onclick="deleteStudent('${student.rollNo}')">Delete</button>
                        </td>
                    </tr>`;
                tableBody.innerHTML += row;
            });
        });
}

function saveStudent() {
    let rollNo = document.getElementById("rollNo").value;
    let name = document.getElementById("name").value;
    let editingRollNo = document.getElementById("editingRollNo").value;

    if (name.trim() === "" || rollNo.trim() === "") {
        showNotification("Please enter both Name and Roll No", "error");
        return;
    }

    let action = editingRollNo ? "update" : "add";

    fetch(`StudentServlet?action=${action}`, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: `rollNo=${rollNo}&name=${name}&oldRollNo=${editingRollNo}`
    }).then(() => {
        showNotification("Student saved successfully!", "success");
        document.getElementById("name").value = "";
        document.getElementById("rollNo").value = "";
        document.getElementById("editingRollNo").value = "";
        loadStudents();
    });
}

function editStudent(rollNo, name) {
    document.getElementById("name").value = name;
    document.getElementById("rollNo").value = rollNo;
    document.getElementById("editingRollNo").value = rollNo;
    showNotification("Student ready to edit", "success");
}

function deleteStudent(rollNo) {
    if (confirm("Are you sure you want to delete this student?")) {
        fetch(`StudentServlet?action=delete&rollNo=${rollNo}`, { method: "GET" })
            .then(() => {
                showNotification("Student Deleted Successfully!", "error");
                loadStudents();
            });
    }
}

function showNotification(message, type = "success") {
    let notif = document.getElementById("notification");
    notif.innerText = message;

    notif.className = "notification " + (type === "error" ? "error" : "");

    notif.classList.add("show");

    setTimeout(() => {
        notif.classList.remove("show");
    }, 5000);
}
