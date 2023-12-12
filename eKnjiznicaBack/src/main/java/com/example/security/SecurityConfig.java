package com.example.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.model.Korisnik;
import com.example.repository.KorisnikRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    Logger log = LoggerFactory.getLogger(this.getClass());
    
    private final KorisnikRepository korisnikRepository;

    @Autowired
    public SecurityConfig(KorisnikRepository korisnikRepository) {
        this.korisnikRepository = korisnikRepository;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
                http.csrf().disable()
                .authorizeRequests()
                .antMatchers("/api/**").permitAll()

                .antMatchers(HttpMethod.GET, "/knjige").hasAnyAuthority("Administrator", "Knjiznicar")
                .antMatchers(HttpMethod.POST, "/knjige").hasAnyAuthority("Administrator", "Knjiznicar")
                .antMatchers(HttpMethod.DELETE, "/knjige/**").hasAnyAuthority("Administrator", "Knjiznicar")
                .antMatchers(HttpMethod.PUT, "/knjige/**").hasAnyAuthority("Administrator", "Knjiznicar")
                .antMatchers(HttpMethod.GET, "/knjige/**").authenticated()

                .antMatchers(HttpMethod.GET, "/korisnici/**").hasAuthority("Administrator")
                .antMatchers(HttpMethod.POST, "/korisnici/**").hasAuthority("Administrator")
                .antMatchers(HttpMethod.DELETE, "/korisnici/**").hasAuthority("Administrator")
                .antMatchers(HttpMethod.PUT, "/korisnici/**").hasAuthority("Administrator")

                .antMatchers("/student/**").hasRole("Student")
                .antMatchers("/knjiznicar/**").hasRole("Knjiznicar")
                .antMatchers("/admin/**").hasRole("Administrator")
                .anyRequest().permitAll();
                http.headers().frameOptions().disable();
    }

    @Override
    @Bean
    public UserDetailsService userDetailsService() {
        return new UserDetailsService() {

            @Override
            public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

                Korisnik account = korisnikRepository.findByKorisnickoIme(username);
                log.info("The user ({}) logged has authority {}", username, account.getRazinaOvlasti());
                // TODO: Add password hashing
                return new User(account.getKorisnickoIme(), "{noop}" + account.getLozinka(), true, true, true, true,
                        AuthorityUtils.createAuthorityList(account.getRazinaOvlasti().toString()));
            }

        };
    }

    @Bean
	public PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

}


