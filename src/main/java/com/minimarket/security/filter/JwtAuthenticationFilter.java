package com.minimarket.security.filter;

import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.security.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.converter.xml.SourceHttpMessageConverter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {// esto hace que se ejecute una vez por petición

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService customUserDetailsService;

    public JwtAuthenticationFilter(
        JwtUtil jwtUtil,
        CustomUserDetailsService customUserDetailsService){

        this.jwtUtil = jwtUtil;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain) throws ServletException, IOException {

            //con esta maravilla evitamos que nos de error cuando se nos quede un token viejo en los headers >:)
            String path = request.getServletPath();

            if (path.equals("/auth/login") || path.equals("/auth/register")) {
                
                filterChain.doFilter(request, response);
                return;
            }
           
           
           
            String authHeader = request.getHeader("Authorization");

            System.out.println("=== SE HA ENTRADO AL FILTRO JWT ===");
            System.out.println("HEADER: " + authHeader);

            String token = null;
            String username = null;

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                
                token = authHeader.substring(7);

                username = jwtUtil.extractUsername(token);

                System.out.println("USERNAME EXTRAIDO: " + username);
            }
            
            if (username != null && 
                    SecurityContextHolder.getContext().getAuthentication() == null) {

                UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);
                    
                System.out.println("VALIDADANDO TOKEN...");

                if (jwtUtil.validateToken(token, userDetails)) {
                    
                    System.out.println("TOKEN VALIDO >:D");
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    System.out.println("USUARIO AUTENTICADO ");
                }
        }

        filterChain.doFilter(request, response);
    }   
}
