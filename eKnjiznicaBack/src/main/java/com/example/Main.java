package com.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.example.model.Korisnik;
import com.example.model.Korisnik.RazinaOvlasti;
import com.example.service.KorisnikService;

@SpringBootApplication
public class Main implements CommandLineRunner {

    private final Logger LOG = LoggerFactory.getLogger(getClass());
    private final KorisnikService korisnikService;

    @Autowired
    public Main(KorisnikService korisnikService)  {
    this.korisnikService = korisnikService;
    }
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Override
    public void run(String... strings) throws Exception {
      //Populating embedded database here
      Korisnik admin = new Korisnik();
      admin.setKorisnickoIme("admin");
      admin.setLozinka("admin");
      admin.setRazinaOvlasti(RazinaOvlasti.Administrator);
      Korisnik knjiznicar = new Korisnik();
      knjiznicar.setKorisnickoIme("kretko");
      knjiznicar.setLozinka("kretko");
      knjiznicar.setRazinaOvlasti(RazinaOvlasti.Knjiznicar);
      Korisnik student = new Korisnik();
      student.setKorisnickoIme("naivac");
      student.setLozinka("naivac");
      student.setRazinaOvlasti(RazinaOvlasti.Student);

      korisnikService.insert(admin);
      korisnikService.insert(knjiznicar);
      korisnikService.insert(student);
      LOG.info("Bootstrap: Done saving users.");
    }

    @Bean
	  public WebMvcConfigurer corsConfigurer() {
	  	return new WebMvcConfigurer() {
	  		@Override
	  		public void addCorsMappings(CorsRegistry registry) {
	  			registry.addMapping("/**")
          .allowedOrigins("http://localhost:8081")
          .allowCredentials(true)
          .allowedMethods("GET","POST","DELETE","PUT","PATCH","OPTIONS");
	  		}
	  	};
	  }
}