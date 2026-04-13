package backend.academy.linktracker.scrapper.data;

import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "app.database.access-type=SQL")
class SqlRepositoryTest extends AbstractRepositoryTest {
}
