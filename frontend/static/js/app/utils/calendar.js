import { CALENDAR_WEEK_LENGTH } from "../core/constants.js";
import { dateKey, toDateKey } from "./formatters.js";

export const scheduledProfessionalAppointmentCounts = (appointments) =>
	appointments
		.filter((appointment) => appointment.status === "SCHEDULED")
		.reduce((counts, appointment) => {
			const appointmentDateKey = dateKey(appointment.scheduledAt);
			counts[appointmentDateKey] = (counts[appointmentDateKey] || 0) + 1;
			return counts;
		}, {});

export const calendarMonthLabel = (year, monthIndex) => {
	const month = new Date(year, monthIndex, 1)
		.toLocaleDateString("es-ES", { month: "long" });
	return `${month.charAt(0).toUpperCase()}${month.slice(1)} ${year}`;
};

export const professionalCalendarDays = ({ year, monthIndex, appointments }) => {
	const firstDay = new Date(year, monthIndex, 1);
	const daysInMonth = new Date(year, monthIndex + 1, 0).getDate();
	const leadingDays = (firstDay.getDay() + 6) % CALENDAR_WEEK_LENGTH;
	const totalCells = Math.ceil((leadingDays + daysInMonth) / CALENDAR_WEEK_LENGTH) * CALENDAR_WEEK_LENGTH;
	const todayKey = toDateKey(new Date());
	const counts = scheduledProfessionalAppointmentCounts(appointments);

	return Array.from({ length: totalCells }, (_value, index) => {
		const date = new Date(year, monthIndex, index - leadingDays + 1);
		const key = toDateKey(date);
		return {
			key,
			day: date.getDate(),
			currentMonth: date.getMonth() === monthIndex,
			today: key === todayKey,
			appointmentCount: counts[key] || 0
		};
	});
};
