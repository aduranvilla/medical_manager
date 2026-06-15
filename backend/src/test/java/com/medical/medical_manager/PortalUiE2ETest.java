package com.medical.medical_manager;

import com.medical.medical_manager.model.AppointmentStatus;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
import com.medical.medical_manager.model.Role;
import com.medical.medical_manager.model.UserAccount;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import static org.assertj.core.api.Assertions.assertThat;

class PortalUiE2ETest extends E2ETestSupport {
	private WebDriver driver;
	private WebDriverWait wait;

	@BeforeEach
	void openBrowser() {
		driver = new ChromeDriver(chromeOptions());
		wait = new WebDriverWait(driver, Duration.ofSeconds(20));
	}

	@AfterEach
	void closeBrowser() {
		if (driver != null) {
			driver.quit();
		}
	}

	@Test
	void shouldShowUsersOnAdminUserInterface() {
		String suffix = nextSuffix("ui-admin");
		InitialTestData initialTestData = createAdminUiTestData(suffix);

		loginViaUi(initialTestData.adminUser().getUsername());

		waitForText("Administración de usuarios");
		waitForText(initialTestData.adminUser().getFullName());
		waitForTextInPagedList(initialTestData.professionalUser().getFullName());
		waitForTextInPagedList(initialTestData.patientUser().getFullName());
		assertThat(driver.getCurrentUrl()).endsWith("/admin");
	}

	@Test
	void shouldCheckAllProfessionalWorkflows() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("ui-professional"));
		UiClinicalData clinicalData = createUiClinicalData(
			initialTestData,
			"UI",
			initialTestData.patientUser(),
			initialTestData.professionalUser()
		);

		loginViaUi(initialTestData.professionalUser().getUsername());
		waitForText(initialTestData.professionalUser().getFullName());
		waitForText("Pacientes");
		waitForText(clinicalData.appointmentReason());

		openPortalPage("/pacientes");
		waitForTextInPagedList(initialTestData.patientUser().getFullName());
		waitForText(initialTestData.patient().getInsuranceNumber());

		openPortalPage("/citas");
		waitForText(clinicalData.appointmentReason());
		waitForText(initialTestData.patientUser().getFullName());

		openPortalPage("/recetas");
		selectFirstOptionContaining(initialTestData.patientUser().getFullName());
		waitForText(clinicalData.medication());

		openPortalPage("/resultados-medicos");
		selectFirstOptionContaining(initialTestData.patientUser().getFullName());
		waitForText(clinicalData.testName());
		clickButtonWithText("Informes médicos");
		waitForText(clinicalData.diagnosis());

		openPortalPage("/vacunas");
		selectFirstOptionContaining(initialTestData.patientUser().getFullName());
		waitForText(clinicalData.vaccineName());

		openPortalPage("/mensajes");
		waitForText(clinicalData.messageContent());
	}

	@Test
	void shouldCheckAllPatientWorkflows() {
		InitialTestData initialTestData = createInitialTestData(nextSuffix("ui-patient"));
		UiClinicalData clinicalData = createUiClinicalData(
			initialTestData,
			"paciente UI",
			initialTestData.professionalUser(),
			initialTestData.patientUser()
		);

		loginViaUi(initialTestData.patientUser().getUsername());
		waitForText(initialTestData.patientUser().getFullName());
		waitForText(clinicalData.appointmentReason());

		openPortalPage("/historial");
		waitForText(clinicalData.appointmentReason());
		waitForText(clinicalData.medication());
		waitForText(clinicalData.diagnosis());
		waitForText(clinicalData.testName());
		waitForText(clinicalData.vaccineName());

		openPortalPage("/citas");
		waitForText(clinicalData.appointmentReason());

		openPortalPage("/recetas");
		waitForText(clinicalData.medication());

		openPortalPage("/resultados-medicos");
		selectFirstOptionContaining(initialTestData.professionalUser().getFullName());
		waitForText(clinicalData.diagnosis());
		waitForText(clinicalData.testName());

		openPortalPage("/vacunas");
		waitForText(clinicalData.vaccineName());

		openPortalPage("/mensajes");
		waitForText(clinicalData.messageContent());

		openPortalPage("/perfil");
		waitForText(initialTestData.patient().getInsuranceNumber());
		waitForText(initialTestData.patient().getBloodType());

		openPortalPage("/alertas");
		waitForText(clinicalData.medication());
		waitForText(clinicalData.testName());
	}

	private UiClinicalData createUiClinicalData(InitialTestData initialTestData, String label, UserAccount messageSender, UserAccount messageRecipient) {
		UiClinicalData clinicalData = new UiClinicalData(
			"Cita " + label + " " + initialTestData.suffix(),
			"Receta " + label + " " + initialTestData.suffix(),
			"Diagnostico " + label + " " + initialTestData.suffix(),
			"Prueba " + label + " " + initialTestData.suffix(),
			"Vacuna " + label + " " + initialTestData.suffix(),
			"Mensaje " + label + " " + initialTestData.suffix()
		);
		createAppointment(initialTestData, nextAppointmentTime(), clinicalData.appointmentReason(), AppointmentStatus.SCHEDULED);
		createPrescription(initialTestData, clinicalData.medication());
		createMedicalReport(initialTestData, clinicalData.diagnosis());
		createMedicalTest(initialTestData, clinicalData.testName());
		createVaccine(initialTestData, clinicalData.vaccineName());
		createMessage(initialTestData, messageSender, messageRecipient, clinicalData.messageContent());
		return clinicalData;
	}

	private void loginViaUi(String username) {
		driver.get(baseUrl("/login"));
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys(username);
		driver.findElement(By.name("password")).sendKeys(DEFAULT_PASSWORD);
		driver.findElement(By.cssSelector("button[type='submit']")).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".topbar")));
	}

	private InitialTestData createAdminUiTestData(String suffix) {
		String id = suffix.replaceAll("\\D", "");
		UserAccount adminUser = createUser(
			"admin.ui." + id,
			"AAA Admin " + suffix,
			"admin." + suffix + "@medical.es",
			testDocumentNumber("A", id),
			Role.ADMIN
		);
		UserAccount professionalUser = createUser(
			"doctor.ui." + id,
			"AAA Doctor " + suffix,
			"doctor." + suffix + "@medical.es",
			testDocumentNumber("D", id),
			Role.PROFESSIONAL
		);
		Professional professional = createProfessional(professionalUser, "Medicina interna", "COL" + id);
		UserAccount patientUser = createUser(
			"patient.ui." + id,
			"AAA Paciente " + suffix,
			"patient." + suffix + "@medical.es",
			testDocumentNumber("P", id),
			Role.PATIENT
		);
		Patient patient = createPatient(patientUser, testInsuranceNumber("S", id));
		return new InitialTestData(suffix, adminUser, professionalUser, professional, patientUser, patient);
	}

	private void openPortalPage(String path) {
		driver.get(baseUrl(path));
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".topbar")));
	}

	private void waitForText(String text) {
		wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), text));
	}

	private void waitForTextInPagedList(String text) {
		for (int attempts = 0; attempts < 10; attempts++) {
			if (driver.findElement(By.tagName("body")).getText().contains(text)) {
				return;
			}
			if (!clickMoreResultsButton()) {
				break;
			}
		}
		waitForText(text);
	}

	private boolean clickMoreResultsButton() {
		for (WebElement button : driver.findElements(By.xpath("//button[normalize-space()='Más resultados' or normalize-space()='Siguiente']"))) {
			if (button.isDisplayed() && button.isEnabled()) {
				button.click();
				return true;
			}
		}
		return false;
	}

	private void clickButtonWithText(String text) {
		WebElement button = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='" + text + "']")));
		button.click();
	}

	private void selectFirstOptionContaining(String text) {
		WebElement selectElement = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("select")));
		Select select = new Select(selectElement);
		for (WebElement option : select.getOptions()) {
			if (option.getText().contains(text)) {
				option.click();
				return;
			}
		}
		throw new AssertionError("No select option contains: " + text);
	}

	private ChromeOptions chromeOptions() {
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--headless=new");
		options.addArguments("--disable-gpu");
		options.addArguments("--no-sandbox");
		options.addArguments("--disable-dev-shm-usage");
		options.addArguments("--window-size=1366,900");
		return options;
	}

	private record UiClinicalData(
		String appointmentReason,
		String medication,
		String diagnosis,
		String testName,
		String vaccineName,
		String messageContent
	) {
	}
}
