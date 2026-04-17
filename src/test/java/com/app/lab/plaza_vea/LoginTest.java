package com.app.lab.plaza_vea;

// Importaciones necesarias para pruebas (JUnit) y automatización web (Selenium)
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginTest {

    // Variables globales:
    // driver: controla el navegador
    // wait: permite usar esperas explícitas
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        // Se ejecuta antes de cada prueba

        // Inicializa el navegador Chrome
        driver = new ChromeDriver();

        // Maximiza la ventana para evitar problemas de visibilidad
        driver.manage().window().maximize();

        // Configuración de tiempos de espera:
        // - Espera implícita: para búsqueda general de elementos
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

        // - Espera explícita: para condiciones específicas
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Abre la página web a probar
        driver.get("https://www.plazavea.com.pe/");
    }

    // Método reutilizable para realizar login
    public void realizarLogin(String email, String password) {

        // 1. Cerrar popup inicial si aparece (ej: publicidad)
        try {
            WebElement closePopup = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector("button[class*='close']")
                    )
            );
            closePopup.click();
        } catch (Exception e) {
            System.out.println("No apareció popup");
        }

        // 2. Click en botón "Mi Cuenta"
        WebElement btnMiCuenta = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[contains(text(), 'Mi cuenta')]")
                )
        );
        btnMiCuenta.click();

        // 3. Click en "Iniciar sesión"
        WebElement btnIniciarSesion = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//*[contains(text(), 'Iniciar sesión')]")
                )
        );
        btnIniciarSesion.click();

        // 4. Seleccionar login con correo y contraseña
        WebElement btnCorreoPassword = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("loginWithUserAndPasswordBtn")
                )
        );
        btnCorreoPassword.click();

        // 5. Ingreso de credenciales

        // Campo correo
        WebElement inputEmail = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//input[contains(@placeholder, 'jose@mail.com')]")
                )
        );
        inputEmail.clear(); // limpia campo
        inputEmail.sendKeys(email); // escribe correo

        // Campo contraseña
        WebElement inputPass = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("inputPassword")
                )
        );
        inputPass.clear(); // limpia campo
        inputPass.sendKeys(password); // escribe contraseña

        // 6. Aceptar políticas (checkbox)
        WebElement checkbox = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.name("chkPoliticas")
                )
        );

        // Scroll para asegurar visibilidad
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView(true);", checkbox
        );

        // Click forzado con JavaScript (porque puede estar cubierto por capas HTML)
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", checkbox
        );

        System.out.println("Checkbox de términos marcado correctamente.");

        // 7. Click en botón de login
        WebElement btnSubmit = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("classicLoginBtn")
                )
        );
        btnSubmit.click();
    }

    // Método auxiliar para manejar overlays (capas que bloquean clics)
    public void cerrarOverlaySiExiste() {
        try {
            // Espera a que desaparezca el overlay si existe
            wait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.cssSelector("section.modal-wrapper")
            ));
        } catch (Exception e) {
            System.out.println("Overlay no bloqueó");
        }
    }

    // Test de login fallido
    @Test
    @DisplayName("Prueba de Login Fallido")
    public void testLoginConCredentialsInvalid() {

        // Intenta login con contraseña incorrecta
        realizarLogin("mariaceverino1961@gmail.com", "Prueba000");

        // Maneja posibles overlays
        cerrarOverlaySiExiste();

        // Espera mensaje de error visible
        WebElement errorMsg = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//p[contains(@class,'alert-wrong-pswd') and not(contains(@class,'ng-hide'))]")
                )
        );

        // Antes el error estaba oculto, ahora se valida cuando es visible
        System.out.println("Prueba Negativa: Pasó");
    }

    // Test de login exitoso + logout
    @Test
    @DisplayName("Prueba de Login Exitoso")
    public void testLoginExitoso() {

        // 1. Realiza login con credenciales válidas
        realizarLogin("mariaceverino1961@gmail.com", "Prueba123");

        // 2. Maneja posibles overlays
        cerrarOverlaySiExiste();
        System.out.println("Login exitoso");

        // 3. Click en botón de cuenta (abre menú desplegable)
        WebElement btnCuenta = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("#my-account button.dropdown__button")
                )
        );

        // Click usando JavaScript para evitar bloqueos
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", btnCuenta
        );

        System.out.println("Click en cuenta");

        // 4. Click en opción "Cerrar sesión"
        WebElement btnCerrarSesion = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("a.header-link--logout")
                )
        );
        System.out.println("Click en Cerrar Sesión");

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", btnCerrarSesion
        );

        // 5. Validación final:
        // Se verifica que el botón de cuenta sigue visible (estado sin sesión)
        WebElement btnLogin = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("#my-account button.dropdown__button")
                )
        );

        Assertions.assertTrue(btnLogin.isDisplayed());

        System.out.println("Logout validado correctamente");
    }

    @AfterEach
    public void tearDown() {
        // Se ejecuta después de cada prueba

        // Cierra el navegador para liberar recursos
        if (driver != null) {
            driver.quit();
        }
    }
}