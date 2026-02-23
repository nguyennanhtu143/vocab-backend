package com.olh.vocablearning.repository.base;

import org.springframework.data.repository.NoRepositoryBean;

import java.sql.Connection;

@NoRepositoryBean
public interface JDBCBaseRepository {
  void rollback(Connection connection);

  void closeConnection(Connection connection);

  void checkAffectedRows(int rowsInsertedCount, Connection connection);
}
