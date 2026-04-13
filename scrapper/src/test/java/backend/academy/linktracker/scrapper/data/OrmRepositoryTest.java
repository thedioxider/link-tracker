package backend.academy.linktracker.scrapper.data;

import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "app.database.access-type=ORM")
class OrmRepositoryTest extends AbstractRepositoryTest {
}
