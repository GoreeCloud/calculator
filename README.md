# GoreeCloud Calculator

Calculate without limits.

Native Android-only calculator planned for offline everyday mathematics, scientific calculations, conversions and advanced tools. No ads or mandatory accounts.

## Development

The dependency-free initial math library is under math-engine/. On a JDK 21 development host run:

    sh math-engine/test.sh

The library targets Java 8 bytecode as an interim Android-compatible implementation; Codi migration remains gated on equivalent capability and qualification. No Android application, APK or release exists yet. See docs/ for roadmap and verified scope.

## Security and licensing

No network or I/O in the math core; bounded parser and exact rational arithmetic. Report vulnerabilities privately through https://github.com/GoreeCloud/support/security/advisories/new. Apache-2.0; original implementation and documentation, no imported competitor code.
