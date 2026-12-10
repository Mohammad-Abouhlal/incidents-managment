-- Führt die teilweise angelegte Domain-/Security-Migration zurück.
-- Erst ausführen, wenn die Migration 003 aufgrund eines SQL- oder Reserved-Keyword-Fehlers abgebrochen ist.

BEGIN
  FOR obj IN (SELECT table_name FROM user_tables WHERE table_name IN (
    'INCIDENT_NOTIFICATION','INCIDENT','REFRESH_TOKEN','USER_ROLE','USER_ACCOUNT','ROLE_PERMISSION','PERMISSION','ROLE',
    'SICK_LEAVE','LEAVE_APPROVAL_HISTORY','LEAVE_REQUEST','EMPLOYEE_VACATION_BALANCE',
    'VACATION_POLICY','HOLIDAY','ZEIT_ERFASSUNG','CUSTOMER','WORK_LOCATION','DEPARTMENT'
  )) LOOP
    EXECUTE IMMEDIATE 'DROP TABLE ' || obj.table_name || ' CASCADE CONSTRAINTS PURGE';
  END LOOP;
END;
/

DECLARE
  procedure drop_column_if_exists(column_name_in varchar2) is
  begin
    for col in (select column_name from user_tab_columns
                where table_name='EMPLOYEE' and column_name=upper(column_name_in)) loop
      execute immediate 'ALTER TABLE employee DROP COLUMN ' || col.column_name;
    end loop;
  end;
  procedure drop_constraint_if_exists(constraint_name_in varchar2) is
  begin
    for con in (select constraint_name from user_constraints
                where table_name='EMPLOYEE' and constraint_name=upper(constraint_name_in)) loop
      execute immediate 'ALTER TABLE employee DROP CONSTRAINT ' || con.constraint_name;
    end loop;
  end;
begin
  drop_column_if_exists('department_id');
  drop_column_if_exists('manager_id');
  drop_column_if_exists('work_location_id');
  drop_column_if_exists('version');
  drop_constraint_if_exists('uk_employee_email');
end;
/
