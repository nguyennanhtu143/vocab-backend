package com.olh.vocablearning.repository.base.impl;

import com.olh.vocablearning.exception.base.InternalServerError;
import com.olh.vocablearning.repository.base.JDBCBaseRepository;
import lombok.RequiredArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;

@RequiredArgsConstructor
public class JDBCBaseRepositoryImpl implements JDBCBaseRepository {

  @Override
  public void rollback(Connection connection) {
    if (connection != null) {
      try {
        connection.rollback();
        throw new InternalServerError();
      } catch (SQLException ex) {
        throw new InternalServerError();
      }
    }
  }

  @Override
  public void closeConnection(Connection connection) {
    if (connection != null) {
      try {
        connection.setAutoCommit(true);
        connection.close();
      } catch (SQLException e) {
        throw new InternalServerError();
      }
    }
  }

  @Override
  public void checkAffectedRows(int rowsInsertedCount, Connection connection) {
    if (rowsInsertedCount == 0) {
      this.rollback(connection);
      throw new InternalServerError();
    }
  }
}
