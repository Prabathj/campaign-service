
Why need a JwtAuthenticationConverter?

* Maps Auth0's "permissions" claim to Spring Security authorities.
*
* By default, Spring reads "scope"/"scp" and prefixes each authority
* with "SCOPE_". We instead read the RBAC permissions array and use
* no prefix, allowing checks such as hasAuthority("create:campaigns").
*
* Requires Auth0's "Add Permissions in the Access Token" setting.
* Checks assigned user permissions, rather than requested token scopes.

`{
  "scope": "read:campaigns",
  "permissions": [
            "read:campaigns",
            "create:campaigns"
  ]
}`