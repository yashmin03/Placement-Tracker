-- ANSI SQL practice set (run in any SQL console against the schema)
-- 1. Students eligible for each company (JOIN with condition)
SELECT s.name, c.name AS company FROM students s JOIN companies c ON s.cgpa >= c.min_cgpa;
-- 2. Second highest CGPA (subquery)
SELECT MAX(cgpa) FROM students WHERE cgpa < (SELECT MAX(cgpa) FROM students);
-- 3. Companies with more than 1 application (GROUP BY + HAVING)
SELECT c.name, COUNT(*) AS n FROM applications a JOIN companies c ON c.id=a.company_id GROUP BY c.name HAVING COUNT(*) > 1;
-- 4. Students who never applied (LEFT JOIN / IS NULL)
SELECT s.name FROM students s LEFT JOIN applications a ON a.student_id=s.id WHERE a.id IS NULL;
-- 5. Rank students by CGPA (window function)
SELECT name, cgpa, DENSE_RANK() OVER (ORDER BY cgpa DESC) AS rnk FROM students;
-- 6. Conversion rate per company (CASE)
SELECT c.name, 100.0*SUM(CASE WHEN a.status='SELECTED' THEN 1 ELSE 0 END)/COUNT(a.id) AS pct_selected
FROM companies c LEFT JOIN applications a ON a.company_id=c.id GROUP BY c.name;
