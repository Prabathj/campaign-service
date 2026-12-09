package com.msms.campaign_service.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.client.*;
import org.springframework.security.oauth2.client.endpoint.RestClientClientCredentialsTokenResponseClient;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;


import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Collections;

@Configuration
public class AccountAuthClientConfig {

    /**
     * Configures a custom OAuth2 Manager for client credentials grant types.
     * <p>
     * Customization is required because identity providers like Auth0 require a non-standard
     * 'audience' parameter during the token exchange flow. This bean builds a dedicated
     * RestClient to handle token requests with specific connect/read timeouts and injects
     * the mandatory 'audience' parameter into the request payload.
     * </p>
     */
    @Bean
    public OAuth2AuthorizedClientManager accountAuthorizedClientManager(
            ClientRegistrationRepository registrations,
            OAuth2AuthorizedClientService authorizedClientService,
            @Value("${app.account.audience}") String audience,
            @Value("${app.account.connect-timeout}") Duration connectTimeout,
            @Value("${app.account.read-timeout}") Duration readTimeout
    ){
        var tokenClient=
            new RestClientClientCredentialsTokenResponseClient();

        // Auth0 specific customization: Appending the non-standard 'audience' parameter
        tokenClient.addParametersConverter( grantReq -> {
                        var parameters = new LinkedMultiValueMap<String,String>();
                        parameters.add("audience", audience);
                        return parameters;
                    }
        );

        // Configure a dedicated RestClient for token retrieval to enforce network timeouts
        RestClient tokenRestClient = RestClient.builder()
                .requestFactory(requestFactory(connectTimeout,readTimeout))
                .build();

        tokenClient.setRestClient(tokenRestClient);

        // Bind the tailored token client to the provider
        OAuth2AuthorizedClientProvider provider =
                OAuth2AuthorizedClientProviderBuilder.builder()
                .clientCredentials(configurer->
                        configurer.accessTokenResponseClient(tokenClient))
                .build();
        var manager =
                new AuthorizedClientServiceOAuth2AuthorizedClientManager(
                        registrations,
                        authorizedClientService
                );
        manager.setAuthorizedClientProvider(provider);
        return manager;
    }

    @Bean
    public RestClient accountRestClient(
            RestClient.Builder builder,
            @Qualifier("accountAuthorizedClientManager")
            OAuth2AuthorizedClientManager authorizedClientManager,
            @Value("${app.account.base-url}") String baseUrl,
            @Value("${app.account.connect-timeout}") Duration connectionTimeOut,
            @Value("${app.account.read-timeout}") Duration readTimeOut
    ){
        OAuth2ClientHttpRequestInterceptor oauthInterceptor=
                new OAuth2ClientHttpRequestInterceptor(authorizedClientManager);

        // Explicitly scope this client to 'account-service'
        oauthInterceptor.setClientRegistrationIdResolver(
                request -> "account-service");

        //Set your custom principal name ("campaign-service") here
        var servicePrincipal=
            new UsernamePasswordAuthenticationToken(
                    "campaign-service",
                    null
            );
        oauthInterceptor.setPrincipalResolver(
                request -> servicePrincipal
        );
        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory(connectionTimeOut,readTimeOut))
                .requestInterceptor(oauthInterceptor)
                .build();
    }

    private JdkClientHttpRequestFactory requestFactory(
            Duration connectionTimeOut,
            Duration readTimeOut
    ){
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(connectionTimeOut)
                .build();

        var factory=  new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(readTimeOut);
        return  factory;
    }

}
