document.getElementById("exportBtn").addEventListener("click", exportReport);
document.getElementById("clearBtn").addEventListener("click", clearForm);

function exportReport() {
	clearMessages();
	const type = document.getElementById("typeDropdown").value;
	const fromDate = document.getElementById("fromDate").value;
	const toDate = document.getElementById("toDate").value;

	if (exportBtn.disabled) return;

	if (!type) {
		showError("Please select Report type !");
		return;
	}

	if (!fromDate || !toDate) {
		showError("Please select both dates !");
		return;
	}

	const startDate = new Date(fromDate);
	const endDate = new Date(toDate);
	const today = new Date();

	startDate.setHours(0, 0, 0, 0);
	endDate.setHours(0, 0, 0, 0);
	today.setHours(0, 0, 0, 0);

	if (startDate > today && endDate > today) {
		showError("Start Date & End Date cannot be future dates !");
		return;
	}

	if (startDate > today) {
		showError("Start Date cannot be a future date !");
		return;
	}

	if (endDate > today) {
		showError("End Date cannot be a future date !");
		return;
	}

	if (startDate > endDate) {
		showError("Start Date cannot be greater than End Date !");
		return;
	}

	const url =
		`/AVIReportingTool/reports/export` +
		`?type=${type}&fromDate=${fromDate}&toDate=${toDate}`;

	showSpinner();

	fetch(url)
		.then(response => {

			const hasData = response.headers.get("has-data");

			if (hasData === "false") {
				throw new Error("No data available for the selected Report type!");
			}

			if (!response.ok) {
				throw new Error("Failed to generate report. Please try again !");
			}

			return response.blob();
		})
		.then(blob => {

			if (!blob || blob.size === 0) {
				throw new Error("No data available for the selected Report type!");
			}

			const now = new Date();
			const months = ["JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"];
			const day = String(now.getDate()).padStart(2, "0");
			const month = months[now.getMonth()];
			const year = now.getFullYear();
			const hours = String(now.getHours()).padStart(2, "0");
			const minutes = String(now.getMinutes()).padStart(2, "0");
			const seconds = String(now.getSeconds()).padStart(2, "0");

			const timestamp = `${day}${month}${year}_${hours}${minutes}${seconds}`;
			const fileName = `${type}_Report_${timestamp}.xlsx`;

			const downloadUrl = window.URL.createObjectURL(blob);
			const a = document.createElement("a");
			a.href = downloadUrl;
			a.download = fileName;
			document.body.appendChild(a);
			a.click();
			a.remove();

			window.URL.revokeObjectURL(downloadUrl);
			showSuccess("Report generated successfully !");
		})
		.catch(error => {
			showError(error.message);
		})
		.finally(() => {
			hideSpinner();
		});

}

function showSpinner() {
	document.getElementById("loadingSpinner").classList.remove("hidden");
	document.getElementById("exportBtn").disabled = true;
	document.getElementById("clearBtn").disabled = true;
}

function hideSpinner() {
	document.getElementById("loadingSpinner").classList.add("hidden");
	document.getElementById("exportBtn").disabled = false;
	document.getElementById("clearBtn").disabled = false;
}

function clearForm() {
	document.getElementById("typeDropdown").value = "";
	document.getElementById("fromDate").value = "";
	document.getElementById("toDate").value = "";
	clearMessages();
}

function showError(msg) {
	const el = document.getElementById("errorMsg");
	resetMessage(el);
	el.innerText = msg;
	el.classList.add("fade-out");
}

function showSuccess(msg) {
	const el = document.getElementById("successMsg");
	resetMessage(el);
	el.innerText = msg;
	el.classList.add("fade-out");
}

function clearMessages() {
	resetMessage(document.getElementById("errorMsg"));
	resetMessage(document.getElementById("successMsg"));
}

function resetMessage(el) {
	el.innerText = "";
	el.classList.remove("fade-out");
	void el.offsetWidth;
	el.style.opacity = "1";
	el.style.visibility = "visible";
}


document.querySelectorAll("button").forEach(button => {
	button.addEventListener("click", function(e) {
		const ripple = document.createElement("span");
		ripple.classList.add("ripple");

		const rect = button.getBoundingClientRect();
		const size = Math.max(rect.width, rect.height);

		ripple.style.width = ripple.style.height = `${size}px`;
		ripple.style.left = `${e.clientX - rect.left - size / 2}px`;
		ripple.style.top = `${e.clientY - rect.top - size / 2}px`;

		button.appendChild(ripple);

		ripple.addEventListener("animationend", () => {
			ripple.remove();
		});
	});
});
