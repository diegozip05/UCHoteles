package es.unican.ps.uchoteles.web;

import java.time.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;

public class ReservarSeleniumIT {
    private WebDriver driver;
    private String baseUrl;
    private boolean acceptNextAlert = true;
    private StringBuffer verificationErrors = new StringBuffer();

    @BeforeEach
    public void setUp() throws Exception {
        driver = new ChromeDriver();
        baseUrl = "http://localhost:8080/UCHoteles/";
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
    }

    @Test
    public void testReservaConExito() throws Exception {
        driver.get(baseUrl);
        driver.findElement(By.id("busqueda:nombre")).click();
        driver.findElement(By.id("busqueda:nombre")).clear();
        driver.findElement(By.id("busqueda:nombre")).sendKeys("Bahía");
        driver.findElement(By.id("busqueda:buscar")).click();
        driver.findElement(By.id("hoteles:entrada")).click();
        driver.findElement(By.id("hoteles:entrada")).clear();
        driver.findElement(By.id("hoteles:entrada")).sendKeys("15/12/2026");
        driver.findElement(By.id("hoteles:salida")).click();
        driver.findElement(By.id("hoteles:salida")).clear();
        driver.findElement(By.id("hoteles:salida")).sendKeys("17/12/2026");
        driver.findElement(By.xpath("//input[@value='ver Disponibilidad']")).click();
        assertEquals("5", driver.findElement(By.xpath("//tr[td[contains(text(),'DOBLE')]]/td[2]")).getText());
        assertEquals("3", driver.findElement(By.xpath("//tr[td[contains(text(),'INDIVIDUAL')]]/td[2]")).getText());
        driver.findElement(By.xpath("//tr[td[contains(text(),'DOBLE')]]/td[4]/input")).click();
        driver.findElement(By.xpath("//tr[td[contains(text(),'DOBLE')]]/td[4]/input")).clear();
        driver.findElement(By.xpath("//tr[td[contains(text(),'DOBLE')]]/td[4]/input")).sendKeys("2");
        driver.findElement(By.id("disponibilidad:reservar")).click();
        assertEquals("Importe total: 400.0 €", driver.findElement(By.xpath("//p[contains(text(),'Importe total')]")).getText());
        driver.findElement(By.id("datos:dni")).click();
        driver.findElement(By.id("datos:dni")).clear();
        driver.findElement(By.id("datos:dni")).sendKeys("12345678Z");
        driver.findElement(By.id("datos:nombre")).click();
        driver.findElement(By.id("datos:nombre")).clear();
        driver.findElement(By.id("datos:nombre")).sendKeys("Diego");
        driver.findElement(By.id("datos:apellido1")).click();
        driver.findElement(By.id("datos:apellido1")).clear();
        driver.findElement(By.id("datos:apellido1")).sendKeys("Alonso");
        driver.findElement(By.id("datos:apellido2")).click();
        driver.findElement(By.id("datos:apellido2")).clear();
        driver.findElement(By.id("datos:apellido2")).sendKeys("Laguillo");
        driver.findElement(By.id("datos:email")).click();
        driver.findElement(By.id("datos:email")).clear();
        driver.findElement(By.id("datos:email")).sendKeys("diego@ejemplo.com");
        new Select(driver.findElement(By.id("datos:tipoTarjeta"))).selectByVisibleText("VISA");
        driver.findElement(By.id("datos:numTarjeta")).click();
        driver.findElement(By.id("datos:numTarjeta")).clear();
        driver.findElement(By.id("datos:numTarjeta")).sendKeys("4111111111111111");
        driver.findElement(By.id("datos:cvc")).click();
        driver.findElement(By.id("datos:cvc")).clear();
        driver.findElement(By.id("datos:cvc")).sendKeys("123");
        driver.findElement(By.id("datos:mes")).click();
        driver.findElement(By.id("datos:mes")).clear();
        driver.findElement(By.id("datos:mes")).sendKeys("12");
        driver.findElement(By.id("datos:anho")).click();
        driver.findElement(By.id("datos:anho")).clear();
        driver.findElement(By.id("datos:anho")).sendKeys("2028");
        driver.findElement(By.id("datos:enviar")).click();
        assertTrue(isElementPresent(By.id("confirmacion:numeroReserva")));
        assertFalse(driver.findElement(By.id("confirmacion:numeroReserva")).getText().isEmpty());
        driver.findElement(By.id("confirmacion:cerrar")).click();
        driver.findElement(By.id("busqueda:nombre")).click();
        driver.findElement(By.id("busqueda:nombre")).clear();
        driver.findElement(By.id("busqueda:nombre")).sendKeys("Bahía");
        driver.findElement(By.id("busqueda:buscar")).click();
        driver.findElement(By.id("hoteles:entrada")).click();
        driver.findElement(By.id("hoteles:entrada")).clear();
        driver.findElement(By.id("hoteles:entrada")).sendKeys("15/12/2026");
        driver.findElement(By.id("hoteles:salida")).click();
        driver.findElement(By.id("hoteles:salida")).clear();
        driver.findElement(By.id("hoteles:salida")).sendKeys("17/12/2026");
        driver.findElement(By.xpath("//input[@value='ver Disponibilidad']")).click();
        assertEquals("3", driver.findElement(By.xpath("//tr[td[contains(text(),'DOBLE')]]/td[2]")).getText());
    }

    @Test
    public void testNoHayDisponibilidad() throws Exception {
        driver.get(baseUrl);
        driver.findElement(By.id("busqueda:nombre")).click();
        driver.findElement(By.id("busqueda:nombre")).clear();
        driver.findElement(By.id("busqueda:nombre")).sendKeys("Bahía");
        driver.findElement(By.id("busqueda:buscar")).click();
        driver.findElement(By.id("hoteles:entrada")).click();
        driver.findElement(By.id("hoteles:entrada")).clear();
        driver.findElement(By.id("hoteles:entrada")).sendKeys("22/12/2026");
        driver.findElement(By.id("hoteles:salida")).click();
        driver.findElement(By.id("hoteles:salida")).clear();
        driver.findElement(By.id("hoteles:salida")).sendKeys("23/12/2026");
        driver.findElement(By.xpath("//input[@value='ver Disponibilidad']")).click();
        assertEquals("No hay disponibilidad, pruebe otras fechas", driver.findElement(By.xpath("//ul[@class='errores']/li")).getText());
    }

    @Test
    public void testHabitacionNoDisponible() throws Exception {
        driver.get(baseUrl);
        driver.findElement(By.id("busqueda:nombre")).click();
        driver.findElement(By.id("busqueda:nombre")).clear();
        driver.findElement(By.id("busqueda:nombre")).sendKeys("Bahía");
        driver.findElement(By.id("busqueda:buscar")).click();
        driver.findElement(By.id("hoteles:entrada")).click();
        driver.findElement(By.id("hoteles:entrada")).clear();
        driver.findElement(By.id("hoteles:entrada")).sendKeys("15/12/2026");
        driver.findElement(By.id("hoteles:salida")).click();
        driver.findElement(By.id("hoteles:salida")).clear();
        driver.findElement(By.id("hoteles:salida")).sendKeys("17/12/2026");
        driver.findElement(By.xpath("//input[@value='ver Disponibilidad']")).click();
        String libres = driver.findElement(By.xpath("//tr[td[contains(text(),'DOBLE')]]/td[2]")).getText();
        driver.findElement(By.xpath("//tr[td[contains(text(),'DOBLE')]]/td[4]/input")).click();
        driver.findElement(By.xpath("//tr[td[contains(text(),'DOBLE')]]/td[4]/input")).clear();
        driver.findElement(By.xpath("//tr[td[contains(text(),'DOBLE')]]/td[4]/input")).sendKeys("6");
        driver.findElement(By.id("disponibilidad:reservar")).click();
        assertEquals("Habitación de tipo DOBLE no disponible", driver.findElement(By.xpath("//ul[@class='errores']/li")).getText());
        driver.findElement(By.id("disponibilidad:volver")).click();
        driver.findElement(By.xpath("//input[@value='ver Disponibilidad']")).click();
        assertEquals(libres, driver.findElement(By.xpath("//tr[td[contains(text(),'DOBLE')]]/td[2]")).getText());
    }

    @AfterEach
    public void tearDown() throws Exception {
        driver.quit();
        String verificationErrorString = verificationErrors.toString();
        if (!"".equals(verificationErrorString)) {
            fail(verificationErrorString);
        }
    }

    private boolean isElementPresent(By by) {
        try {
            driver.findElement(by);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    private boolean isAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (NoAlertPresentException e) {
            return false;
        }
    }

    private String closeAlertAndGetItsText() {
        try {
            Alert alert = driver.switchTo().alert();
            String alertText = alert.getText();
            if (acceptNextAlert) {
                alert.accept();
            } else {
                alert.dismiss();
            }
            return alertText;
        } finally {
            acceptNextAlert = true;
        }
    }
}