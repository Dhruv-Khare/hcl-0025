use school_db;
select * from students;

SELECT name , hometown from students;
SELECT name as student_Name, hometown from students;

SELECT * from students where age>=10 and age<=20;

select * from students where name like "a%";

select * from students where hometown in ("Noida", "Delhi") ORDER BY age DESC;

select * from students ORDER BY age DESC LIMIT 3;

select distinct hometown from students; 


