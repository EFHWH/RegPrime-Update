package com.bayer.cp.agronomicprescription;

import com.sap.cloud.security.xsuaa.XsuaaServiceConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.Jwt;

import com.sap.cloud.security.xsuaa.token.TokenAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity(debug = false)
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
@Profile("secure")
public class SecurityConfiguration {

    private static final String API_ODATA_BASE_PATH = "/api/odata/v2/agronomicprescription";
    private static final String API_REST_BASE_PATH = "/api/rest";

    @Autowired
    XsuaaServiceConfiguration xsuaaServiceConfiguration;

    protected SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))// session
                                                                                                             // is
                                                                                                             // created
                                                                                                             // by
                                                                                                             // approuter
                .authorizeRequests(requests -> requests
                        // AntMatchers and permissions
                        .antMatchers(HttpMethod.GET, API_ODATA_BASE_PATH + "/$metadata").permitAll()
                        .antMatchers(HttpMethod.POST, API_ODATA_BASE_PATH + "/$batch",
                                API_ODATA_BASE_PATH + "/$batch")
                        .hasAuthority("Read")
                        .antMatchers(HttpMethod.POST, API_ODATA_BASE_PATH + "/materialGrp3Grp4")
                        .hasAuthority("EditResultMapping")
                        .antMatchers(HttpMethod.PUT, API_ODATA_BASE_PATH + "/materialGrp3Grp4")
                        .hasAuthority("EditResultMapping")
                        .antMatchers(HttpMethod.DELETE, API_ODATA_BASE_PATH + "/materialGrp3Grp4")
                        .hasAuthority("EditResultMapping")
                        .antMatchers(HttpMethod.GET, API_ODATA_BASE_PATH + "/**").hasAuthority("Read")
                        .antMatchers(HttpMethod.GET, API_ODATA_BASE_PATH + "/getAccessSetting").permitAll()
                        .antMatchers(HttpMethod.POST, API_ODATA_BASE_PATH + "/**").hasAuthority("Create")
                        .antMatchers(HttpMethod.POST, API_ODATA_BASE_PATH + "/uploadExcel" + "*")
                        .hasAuthority("UploadExcel")
                        .antMatchers(HttpMethod.PUT, API_ODATA_BASE_PATH + "/**").hasAuthority("Update")
                        .antMatchers(HttpMethod.DELETE, API_ODATA_BASE_PATH + "/**").hasAuthority("Delete")
                        .antMatchers(HttpMethod.POST, API_REST_BASE_PATH + "/regprime/update")
                        .hasAuthority("UpdateRegprimeData")
                        .antMatchers(HttpMethod.GET, API_REST_BASE_PATH + "/regulatory/materialCodeWithGrp3Grp4")
                        .hasAuthority("GetRegulatoryData")
                        .antMatchers(HttpMethod.POST, API_REST_BASE_PATH + "/s4/regulatory")
                        .hasAuthority("PushRegulatoryDataToS4")
                        .antMatchers(HttpMethod.POST, API_REST_BASE_PATH + "/s4/material")
                        .hasAuthority("UpdateRegprimeData")
                        /*
                         * .antMatchers(HttpMethod.GET, API_REST_BASE_PATH +
                         * "/s4/mvgr3").authenticated()
                         */
                        .antMatchers(HttpMethod.POST, API_REST_BASE_PATH + "/regprime/upload")
                        .hasAuthority("UploadExcel")
                        .antMatchers(HttpMethod.GET, "/v3/api-docs").authenticated()
                        .antMatchers(HttpMethod.GET, "/actuator/**").hasAuthority("Operate")
                        .antMatchers(HttpMethod.GET, "/cloudfoundryapplication").hasAuthority("Operate")
                        .anyRequest().denyAll())

                .oauth2ResourceServer(
                        oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(getJwtAuthoritiesConverter())));
        return http.build();
    }

    // Customizes how GrantedAuthority are derived from a Jwt
    Converter<Jwt, AbstractAuthenticationToken> getJwtAuthoritiesConverter() {
        TokenAuthenticationConverter converter = new TokenAuthenticationConverter(xsuaaServiceConfiguration);
        converter.setLocalScopeAsAuthorities(true); // not applicable in case of multiple xsuaa bindings!
        return converter;
    }
}
