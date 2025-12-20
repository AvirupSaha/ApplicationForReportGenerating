document.getElementById("exportBtn").addEventListener("click", exportReport);
document.getElementById("clearBtn").addEventListener("click", clearForm);

function exportReport() {
	clearMessages();
	const type = document.getElementById("typeDropdown").value;
	const fromDate = document.getElementById("fromDate").value;
	const toDate = document.getElementById("toDate").value;

	if (!type) {
		showError("Please select Report type !");
		return;
	}

	if (!fromDate || !toDate) {
		showError("Please select both dates !");
		return;
	}

	const url =
		`/NGENReportingTool/reports/export` +
		`?type=${type}&fromDate=${fromDate}&toDate=${toDate}`;

	showSpinner();

	fetch(url)
		.then(response => {
			const hasData = response.headers.get("Data-Yes");

			if (hasData === "false") {
				throw new Error("No data available for selected Report type!");
			}

			if (!response.ok) {
				throw new Error("Failed to generate Report!");
			}

			return response.blob();
		})
		.then(blob => {
			if (!blob || blob.size === 0) {
				throw new Error("No data available for the selected Report type!");
			}

			const downloadUrl = window.URL.createObjectURL(blob);
			const a = document.createElement("a");
			a.href = downloadUrl;
			const now = new Date();
			const months = ["JAN", "FEB", "MAR", "APR", "MAY", "JUN",
				"JUL", "AUG", "SEP", "OCT", "NOV", "DEC"];
			const day = String(now.getDate()).padStart(2, "0");
			const month = months[now.getMonth()];
			const year = now.getFullYear();
			const hours = String(now.getHours()).padStart(2, "0");
			const minutes = String(now.getMinutes()).padStart(2, "0");
			const seconds = String(now.getSeconds()).padStart(2, "0");
			const timestamp = `${day}${month}${year}_${hours}${minutes}${seconds}`;

			a.download = `${type}_Report_${timestamp}.xlsx`;

			document.body.appendChild(a);
			a.click();
			a.remove();

			window.URL.revokeObjectURL(downloadUrl);

			showSuccess("Report generated successfully !");
		})
		.catch(err => {
			showError(err.message || "Unexpected error occurred !");
		})
		.finally(() => {
			hideSpinner();
		});
}

function showSpinner() {
	document.getElementById("loadingSpinner").classList.remove("hidden");
	document.getElementById("exportBtn").disabled = true;
}

function hideSpinner() {
	document.getElementById("loadingSpinner").classList.add("hidden");
	document.getElementById("exportBtn").disabled = false;
}

function clearForm() {
	document.getElementById("typeDropdown").value = "";
	document.getElementById("fromDate").value = "";
	document.getElementById("toDate").value = "";
	clearMessages();
}

function showError(msg) {
	document.getElementById("errorMsg").innerText = msg;
}

function showSuccess(msg) {
	document.getElementById("successMsg").innerText = msg;
}

function clearMessages() {
	document.getElementById("errorMsg").innerText = "";
	document.getElementById("successMsg").innerText = "";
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
