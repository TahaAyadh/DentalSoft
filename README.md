# DentalSoft

Run `ma.dentalsoft.admin.AdministrationApp` with the project root as the
working directory. Set `DENTALSOFT_PEPPER` to a Base64-encoded secret of
at least 32 bytes. For local runs, the app also reads `.dentalsoft-pepper`
from the working directory when the environment variable is blank or unset.
Keep the same secret for a database once it contains password hashes.

Login requires a MySQL database with the `utilisateur`, `role`, and
`utilisateur_role` tables and at least one user. Supply your database
settings in `Administration/src/main/resources/application.properties`:

```properties
dataSource.url=jdbc:mysql://localhost:3306/your_database
dataSource.user=your_database_user
dataSource.pass=your_database_password
```

### Test admin

In IntelliJ, select **DentalSoft Local Test** and run it. This launches
`AdministrationApp` with `--local-test` and creates an in-memory database
with the `admin` / `admin123` account. Data resets when the app closes.
The default launch also uses local test mode if `application.properties`
is absent. Pass `--mysql` to require MySQL configuration explicitly.

For a local test database, add `--seed-test-admin` to the IntelliJ
`AdministrationApp` run configuration's **Program arguments** and launch
the app. Once the database tables exist, startup creates the active
`admin` account with the `ADMIN` role and password
`admin123`. An existing account with that login is preserved.
The account persists after removing the program argument.
