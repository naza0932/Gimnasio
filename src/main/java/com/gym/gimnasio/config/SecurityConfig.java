package com.gym.gimnasio.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    //Configurar rutas y reglas de seguridad
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception{

        http
           .authorizeHttpRequests(auth -> auth
            
             //Permite el registro y el acceso a la consola H2
             .requestMatchers("/registro/**", "/recuperar/**","/h2-console/**", "/css/**").permitAll()

             //Permite el acceso al login
             .requestMatchers("/login").permitAll()

             //La gestión de usuarios requiere ser ENTRENADOR
             .requestMatchers("/usuarios/**").hasRole("ENTRENADOR")

             //El perfil requiere ser CLIENTE
             .requestMatchers("/mi-perfil/**").hasRole("CLIENTE")

             //Administrar las reservas y su cancelación requiere ser ENTRENADOR
             .requestMatchers("/reservas/administrar/**", "/reservas/*/cancelar-entrenador").hasRole("ENTRENADOR")

             //Las funciones de reservas del cliente requieren ser CLIENTE
             .requestMatchers("/reservas/**").hasRole("CLIENTE")

              //El cliente puede consultar su membresia así como historial de pagos
             .requestMatchers("/pagos/mi-membresia").hasRole("CLIENTE")

              //Registrar los pagos y consultar clientes morosos solo puede tenerlo ENTRENADOR
             .requestMatchers("/pagos/nuevo", "/pagos/guardar", "/pagos/morosos").hasRole("ENTRENADOR")

             //Crear, editar y cancelarclases requiere ser ENTRENADOR
             .requestMatchers("/clases/nueva", "/clases/guardar", "/clases/*/editar", "/clases/*/actualizar", "/clases/*/cancelar").hasRole("ENTRENADOR")

             //Los usuarios autenticados pueden consultar las clases
             .requestMatchers("/clases/**").authenticated()

             //Consultar los reportes requiere ser ENTRENADOR
             .requestMatchers("/reportes/**").hasRole("ENTRENADOR")

             //Las demás rutas neceistan que el usuario haya iniciado sesión
             .anyRequest().authenticated()
            )

            //Configurar el inicio de sesión utilizando el correo
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("email")
                .defaultSuccessUrl("/inicio", true)
                .permitAll()
            )

            //Configuración del cierre de sesión 
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )

            //Permite el acceso a la consola H2
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

            return http.build();

    }

    //Crear el cifrador de contraseñas usando BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}