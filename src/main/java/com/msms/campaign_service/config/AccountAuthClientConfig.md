* 
* One M2M application can be authorized to access multiple APIs, 
so we need to specify which APIs we plan to access. 
In Auth0 this control by 'audience' request parameter, as this parameter is not standard parameter that Spring supports natively,
We need to build a dedicated RestClient to handle token requests with specific connect/read timeouts and injects
the mandatory 'audience' parameter into the request payload & send to Auth0


`        
        oauthInterceptor.setPrincipalResolver(
                request -> servicePrincipal
        );
`
1. This is a logical identifier for Spring Security to track who is requesting the token
2. In web-login Spring Security automatically resolves principal as the currently logged-in user.
3. But in M2M we need this token to be global so we tell Spring: "Store this token under the name of this application."
4. Now every single request going through this RestClient will use the exact same cached token



