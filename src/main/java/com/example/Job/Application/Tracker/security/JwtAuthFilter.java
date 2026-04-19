package com.example.Job.Application.Tracker.security;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private final JwtUtil jwtUtil;

    private final UserDetailsServiceImpl userDetailsService;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {


        final String auth=request.getHeader("Authorization");

        if(auth==null||!auth.startsWith("Bearer "))
        {
            filterChain.doFilter(request,response);
            return;
        }

        final String jwt=auth.substring(7);

        final String userEmail;
        try{
            userEmail=jwtUtil.extractEmail(jwt);
        }catch (Exception e)
        {
            filterChain.doFilter(request, response);
            return;
        }

        if(userEmail!=null&& SecurityContextHolder.getContext().getAuthentication()==null)
        {
            UserDetails userDetails= userDetailsService.loadUserByUsername(userEmail);

            if(jwtUtil.isTokenVaild(jwt,userDetails))
            {
                UsernamePasswordAuthenticationToken newauthenticationToken=new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
                newauthenticationToken.setDetails(request);
                SecurityContextHolder.getContext().setAuthentication(newauthenticationToken);
            }
        }
        filterChain.doFilter(request,response);
    }
}
