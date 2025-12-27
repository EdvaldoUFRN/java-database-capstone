// loggedPatient.js 
import { getDoctors } from './services/doctorServices.js';
import { createDoctorCard } from './components/doctorCard.js';
import { filterDoctors } from './services/doctorServices.js';
import { bookAppointment } from './services/appointmentRecordService.js';


document.addEventListener("DOMContentLoaded", () => {
  loadDoctorCards();
});

function loadDoctorCards() {
  getDoctors()
    .then(doctors => {
      const contentDiv = document.getElementById("content");
      contentDiv.innerHTML = "";

      doctors.forEach(doctor => {
        const card = createDoctorCard(doctor,showBookingOverlay);
        contentDiv.appendChild(card);
      });
    })
    .catch(error => {
      console.error("Failed to load doctors:", error);
    });
}

export function showBookingOverlay(e, doctor, patient) {
    // Verificação de segurança para evitar erros de 'undefined'
    const times = doctor.availableTimes || [];
    const specialty = doctor.specialization || "N/A";

    const ripple = document.createElement("div");
    ripple.classList.add("ripple-overlay");
    ripple.style.left = `${e.clientX}px`;
    ripple.style.top = `${e.clientY}px`;
    document.body.appendChild(ripple);

    setTimeout(() => ripple.classList.add("active"), 50);

    const modalApp = document.createElement("div");
    modalApp.classList.add("modalApp");

    modalApp.innerHTML = `





    <h2>Book Appointment</h2>
    <label>Patient</label>
    <input class="input-field" type="text" value="${patient.name || 'Patient'}" disabled />
    <label>Doctor</label>
    <input class="input-field" type="text" value="${doctor.name}" disabled />
    <input class="input-field" type="text" value="${specialty}" disabled/>
    <input class="input-field" type="email" value="${doctor.email}" disabled/>
    
    <label>Date</label>
    <input class="input-field" type="date" id="appointment-date" />
    
    <label>Time Slot</label>
    <select class="input-field" id="appointment-time">
      <option value="">Select time</option>
      ${times.map(t => `<option value="${t}">${t}</option>`).join('')}
    </select>
    <button class="confirm-booking">Confirm Booking</button>
    <button class="close-modal">X</button>
  `;
    modalApp.querySelector(".close-modal").addEventListener("click", () => {
        ripple.remove();
        modalApp.remove();
    });
    document.body.appendChild(modalApp);
    setTimeout(() => modalApp.classList.add("active"), 600);

    modalApp.querySelector(".confirm-booking").addEventListener("click", async () => {
        const date = modalApp.querySelector("#appointment-date").value;
        const time = modalApp.querySelector("#appointment-time").value;

        if (!date || !time) {
            alert("Please select both date and time.");
            return;
        }

        const token = localStorage.getItem("token");
        const startTime = time.split('-')[0]; // Pega '14:00' de '14:00-15:00'

        const appointment = {
            doctor: { id: doctor.id },
            patient: { id: patient.id },
            appointmentTime: `${date}T${startTime}:00`, // Formato ISO para LocalDateTime do Java
            status: 0
        };

        try {
            const { success, message } = await bookAppointment(appointment, token);
            if (success) {
                alert("Appointment Booked successfully");
                ripple.remove();
                modalApp.remove();
            } else {
                alert("❌ Failed: " + message);
            }
        } catch (err) {
            console.error(err);
            alert("An error occurred during booking.");
        }
    });
}



// Filter Input
document.getElementById("searchBar").addEventListener("input", filterDoctorsOnChange);
document.getElementById("filterTime").addEventListener("change", filterDoctorsOnChange);
document.getElementById("filterSpecialty").addEventListener("change", filterDoctorsOnChange);



function filterDoctorsOnChange() {
  const searchBar = document.getElementById("searchBar").value.trim();
  const filterTime = document.getElementById("filterTime").value;
  const filterSpecialty = document.getElementById("filterSpecialty").value;


  const name = searchBar.length > 0 ? searchBar : null;
  const time = filterTime.length > 0 ? filterTime : null;
  const specialty = filterSpecialty.length > 0 ? filterSpecialty : null;

  filterDoctors(name, time, specialty)
    .then(response => {
        console.log(response);
      const doctors = response;
      const contentDiv = document.getElementById("content");
      contentDiv.innerHTML = "";

      if (doctors.length > 0) {
        doctors.forEach(doctor => {
          const card = createDoctorCard(doctor);
          contentDiv.appendChild(card);
        });
      } else {
        contentDiv.innerHTML = "<p>No doctors found with the given filters.</p>";
        console.log("Nothing");
      }
    })
    .catch(error => {
      console.error("Failed to filter doctors:", error);
      alert("❌ An error occurred while filtering doctors.");
    });
}

export function renderDoctorCards(doctors) {
  const contentDiv = document.getElementById("content");
  contentDiv.innerHTML = "";

  doctors.forEach(doctor => {
    const card = createDoctorCard(doctor);
    contentDiv.appendChild(card);
  });

}
