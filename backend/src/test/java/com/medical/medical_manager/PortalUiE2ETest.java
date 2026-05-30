package com.medical.medical_manager;

import com.medical.medical_manager.model.AppointmentStatus;
import com.medical.medical_manager.model.Patient;
import com.medical.medical_manager.model.Professional;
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
		Fixture fixture = createAdminUiFixture(suffix);

		loginViaUi(fixture.adminUser().getUsername());

		waitForText("Administración de usuarios");
		waitForText(fixture.adminUser().getFullName());
		waitForTextLoadingMoreResults(fixture.professionalUser().getFullName());
		waitForTextLoadingMoreResults(fixture.patientUser().getFullName());
		assertThat(driver.getCurrentUrl()).endsWith("/administracion-usuarios");
	}

	@Test
	void shouldShowAllProfessionalWorkflowsOnTheUserInterface() {
		Fixture fixture = createFixture(nextSuffix("ui-professional"));
		String appointmentReason = "Cita UI " + fixture.suffix();
		String medication = "Receta UI " + fixture.suffix();
		String diagnosis = "Diagnostico UI " + fixture.suffix();
		String testName = "Prueba UI " + fixture.suffix();
		String vaccineName = "Vacuna UI " + fixture.suffix();
		String messageContent = "Mensaje UI " + fixture.suffix();
		createAppointment(fixture, nextAppointmentTime(), appointmentReason, AppointmentStatus.SCHEDULED);
		createPrescription(fixture, medication);
		createMedicalReport(fixture, diagnosis);
		createMedicalTest(fixture, testName);
		createVaccine(fixture, vaccineName);
		createMessage(fixture, fixture.patientUser(), fixture.professionalUser(), messageContent);

		loginViaUi(fixture.professionalUser().getUsername());
		waitForText(fixture.professionalUser().getFullName());
		waitForText("Pacientes");
		waitForText(appointmentReason);

		openPortalPage("/pacientes");
		waitForTextLoadingMoreResults(fixture.patientUser().getFullName());
		waitForText(fixture.patient().getInsuranceNumber());

		openPortalPage("/citas");
		waitForText(appointmentReason);
		waitForText(fixture.patientUser().getFullName());

		openPortalPage("/recetas");
		selectFirstOptionContaining(fixture.patientUser().getFullName());
		waitForText(medication);

		openPortalPage("/informes-medicos");
		selectFirstOptionContaining(fixture.patientUser().getFullName());
		waitForText(diagnosis);

		openPortalPage("/pruebas-medicas");
		selectFirstOptionContaining(fixture.patientUser().getFullName());
		waitForText(testName);

		openPortalPage("/vacunas");
		selectFirstOptionContaining(fixture.patientUser().getFullName());
		waitForText(vaccineName);

		openPortalPage("/mensajeria");
		waitForText(messageContent);

		openPortalPage("/avisos");
		waitForText(medication);
		waitForText(testName);
		waitForText(vaccineName);
	}

	@Test
	void shouldShowAllPatientWorkflowsOnTheUserInterface() {
		Fixture fixture = createFixture(nextSuffix("ui-patient"));
		String appointmentReason = "Cita paciente UI " + fixture.suffix();
		String medication = "Medicamento paciente UI " + fixture.suffix();
		String diagnosis = "Informe paciente UI " + fixture.suffix();
		String testName = "Prueba paciente UI " + fixture.suffix();
		String vaccineName = "Vacuna paciente UI " + fixture.suffix();
		String messageContent = "Respuesta paciente UI " + fixture.suffix();
		createAppointment(fixture, nextAppointmentTime(), appointmentReason, AppointmentStatus.SCHEDULED);
		createPrescription(fixture, medication);
		createMedicalReport(fixture, diagnosis);
		createMedicalTest(fixture, testName);
		createVaccine(fixture, vaccineName);
		createMessage(fixture, fixture.professionalUser(), fixture.patientUser(), messageContent);

		loginViaUi(fixture.patientUser().getUsername());
		waitForText(fixture.patientUser().getFullName());
		waitForText(appointmentReason);

		openPortalPage("/historial");
		waitForText(appointmentReason);
		waitForText(medication);
		waitForText(diagnosis);
		waitForText(testName);
		waitForText(vaccineName);

		openPortalPage("/citas");
		waitForText(appointmentReason);

		openPortalPage("/recetas");
		waitForText(medication);

		openPortalPage("/pruebas-medicas");
		selectFirstOptionContaining(fixture.professionalUser().getFullName());
		waitForText(testName);

		openPortalPage("/vacunas");
		waitForText(vaccineName);

		openPortalPage("/mensajeria");
		waitForText(messageContent);

		openPortalPage("/perfil");
		waitForText(fixture.patient().getInsuranceNumber());
		waitForText(fixture.patient().getBloodType());

		openPortalPage("/avisos");
		waitForText(medication);
		waitForText(testName);
		waitForText(vaccineName);
	}

	private void loginViaUi(String username) {
		driver.get(baseUrl("/login"));
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys(username);
		driver.findElement(By.name("password")).sendKeys(DEFAULT_PASSWORD);
		driver.findElement(By.cssSelector("button[type='submit']")).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".topbar")));
	}

	private Fixture createAdminUiFixture(String suffix) {
		UserAccount adminUser = createUser(
				"admin." + suffix,
				"AAA Admin " + suffix,
				"admin." + suffix + "@medical.local",
				"ADM-" + suffix,
				com.medical.medical_manager.model.Role.ADMIN
		);
		UserAccount professionalUser = createUser(
				"doctor." + suffix,
				"AAA Doctor " + suffix,
				"doctor." + suffix + "@medical.local",
				"DOC-" + suffix,
				com.medical.medical_manager.model.Role.PROFESSIONAL
		);
		Professional professional = createProfessional(professionalUser, "Medicina interna", "COL-" + suffix);
		UserAccount patientUser = createUser(
				"patient." + suffix,
				"AAA Paciente " + suffix,
				"patient." + suffix + "@medical.local",
				"PAT-" + suffix,
				com.medical.medical_manager.model.Role.PATIENT
		);
		Patient patient = createPatient(patientUser, "SEG-" + suffix);
		return new Fixture(suffix, adminUser, professionalUser, professional, patientUser, patient);
	}

	private void openPortalPage(String path) {
		driver.get(baseUrl(path));
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".topbar")));
	}

	private void waitForText(String text) {
		wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), text));
	}

	private void waitForTextLoadingMoreResults(String text) {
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
		for (WebElement button : driver.findElements(By.xpath("//button[normalize-space()='Más resultados']"))) {
			if (button.isDisplayed() && button.isEnabled()) {
				button.click();
				return true;
			}
		}
		return false;
	}

	private void selectFirstOptionContaining(String text) {
		WebElement selectElement = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("select")));
		Select select = new Select(selectElement);
		select.getOptions().stream()
				.filter(option -> option.getText().contains(text))
				.findFirst()
				.orElseThrow(() -> new AssertionError("No select option contains: " + text))
				.click();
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
}
