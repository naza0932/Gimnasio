/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: SecurityConfig.java
 * Descripción: Configura la seguridad, permisos de acceso y inicio de sesión.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Clase encargada de configurar la seguridad del sistema, define las rutas públicas,
 * permisos de los roles CLIENTE y ENTRENADOR.
 * El inicio y cierre de sesión, así como la protección de las contraseñas.
 */
@Configuration
public class SecurityConfig {

    /**
     * Configura las reglas de acceso a las diferentes rutas del sistema.
     * 
     * @param http permite configurar la seguridad web.
     * @return configuración de seguridad que se aplica a las solicitudes.
     * @throws Exception si ocurre un error al configurar la seguridad. 
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception{

        http
           .authorizeHttpRequests(auth -> auth
            
             //Permite el registro, la recuperación de contraseña, los estilos y la consola H2 sin iniciar sesión.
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

             //Las demás rutas necesitan que el usuario haya iniciado sesión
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

    /**
     * Crear el codificador de contraseñas utilizando BCrypt.
     * Este mecanismo permite guardar las contraseñas protegidas en la base de datos.
     * @return codificador de contraseñas BCrypt.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}