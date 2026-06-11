-- Run this on the database after confirming there are no duplicate documents
-- for the same medical report or medical test.

select medical_report_id, count(*)
from clinical_document
where medical_report_id is not null
group by medical_report_id
having count(*) > 1;

select medical_test_id, count(*)
from clinical_document
where medical_test_id is not null
group by medical_test_id
having count(*) > 1;

create unique index if not exists ux_clinical_document_medical_report_id
on clinical_document (medical_report_id)
where medical_report_id is not null;

create unique index if not exists ux_clinical_document_medical_test_id
on clinical_document (medical_test_id)
where medical_test_id is not null;
