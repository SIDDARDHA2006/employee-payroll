package com.payroll;

import com.payroll.exception.ValidationException;
import com.payroll.model.*;
import com.payroll.util.Money;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PayrollTest {
    private static int passedCount = 0;
    private static int failedCount = 0;

    public static void main(String[] args) {
        System.out.println("---- Salary calculation ----");

        // TC01: Full-Time, basic 85000
        Employee tc01 = EmployeeFactory.create(EmployeeType.FULL_TIME, 1, "EMP001", "Ananya Rao",
                "ananya.rao@company.com", "9876543210", "Engineering", "Software Engineer",
                LocalDate.of(2024, 7, 1), new PayDetails(Money.of(85000), null, null, null, null, null));
        verifySalaryTest("TC01", tc01, Money.of(111750), Money.of(8058), Money.of(103692));

        // TC02: Manager, basic 150000, team of 8
        Employee tc02 = EmployeeFactory.create(EmployeeType.MANAGER, 2, "EMP002", "Vikram Reddy",
                "vikram.reddy@company.com", "9876543211", "Engineering", "Engineering Manager",
                LocalDate.of(2021, 3, 15), new PayDetails(Money.of(150000), null, null, null, null, 8));
        verifySalaryTest("TC02", tc02, Money.of(222750), Money.of(33148), Money.of(189602));

        // TC03: Part-Time, 350 x 80 hours
        Employee tc03 = EmployeeFactory.create(EmployeeType.PART_TIME, 3, "EMP003", "Sneha Varma",
                "sneha.varma@company.com", "9876543212", "Support", "Support Associate",
                LocalDate.of(2025, 1, 10), new PayDetails(null, Money.of(350), new BigDecimal("80"), null, null, null));
        verifySalaryTest("TC03", tc03, Money.of(28000), Money.of(200), Money.of(27800));

        // TC04: Contract, 60000
        Employee tc04 = EmployeeFactory.create(EmployeeType.CONTRACT, 4, "EMP004", "Rahul Naidu",
                "rahul.naidu@company.com", "9876543213", "Design", "UI Consultant",
                LocalDate.of(2025, 6, 1), new PayDetails(null, null, null, Money.of(60000), null, null));
        verifySalaryTest("TC04", tc04, Money.of(60000), Money.of(6000), Money.of(54000));

        // TC05: Intern, stipend 20000
        Employee tc05 = EmployeeFactory.create(EmployeeType.INTERN, 5, "EMP005", "Divya Krishna",
                "divya.krishna@company.com", "9876543214", "Engineering", "ML Intern",
                LocalDate.of(2026, 5, 20), new PayDetails(null, null, null, null, Money.of(20000), null));
        verifySalaryTest("TC05", tc05, Money.of(20000), Money.of(0), Money.of(20000));

        // TC06: Boundary Full-Time, basic 50000
        Employee tc06 = EmployeeFactory.create(EmployeeType.FULL_TIME, 6, "EMP006", "Test Employee",
                "test6@company.com", "9876543215", "Engineering", "Software Engineer",
                LocalDate.of(2024, 7, 1), new PayDetails(Money.of(50000), null, null, null, null, null));
        verifySalaryTest("TC06", tc06, Money.of(66250), Money.of(2000), Money.of(64250));

        // TC07: Boundary Part-Time, 200 x 90 hours
        Employee tc07 = EmployeeFactory.create(EmployeeType.PART_TIME, 7, "EMP007", "Test PartTime",
                "test7@company.com", "9876543216", "Support", "Support Associate",
                LocalDate.of(2025, 1, 10), new PayDetails(null, Money.of(200), new BigDecimal("90"), null, null, null));
        verifySalaryTest("TC07", tc07, Money.of(18000), Money.of(150), Money.of(17850));

        // TC08: Boundary Part-Time, 0 hours
        Employee tc08 = EmployeeFactory.create(EmployeeType.PART_TIME, 8, "EMP008", "Test ZeroHours",
                "test8@company.com", "9876543217", "Support", "Support Associate",
                LocalDate.of(2025, 1, 10), new PayDetails(null, Money.of(200), BigDecimal.ZERO, null, null, null));
        verifySalaryTest("TC08", tc08, Money.of(0), Money.of(0), Money.of(0));

        System.out.println("---- Input validation ----");

        // TC09: Empty name
        verifyValidationTest("TC09", "EMP009", "", "user9@company.com", "9876543210", EmployeeType.FULL_TIME,
                LocalDate.of(2024, 7, 1), new PayDetails(Money.of(50000), null, null, null, null, null),
                "Name must be 2-100 characters: letters, spaces, . ' - only.");

        // TC10: Invalid email "ravi@"
        verifyValidationTest("TC10", "EMP010", "Ravi Kumar", "ravi@", "9876543210", EmployeeType.FULL_TIME,
                LocalDate.of(2024, 7, 1), new PayDetails(Money.of(50000), null, null, null, null, null),
                "Email address is not valid.");

        // TC11: Invalid phone "12345"
        verifyValidationTest("TC11", "EMP011", "Ravi Kumar", "ravi@company.com", "12345", EmployeeType.FULL_TIME,
                LocalDate.of(2024, 7, 1), new PayDetails(Money.of(50000), null, null, null, null, null),
                "Phone must be a 10-digit Indian mobile number starting with 6-9.");

        // TC12: Monthly salary -5000
        verifyValidationTest("TC12", "EMP012", "Ravi Kumar", "ravi@company.com", "9876543210", EmployeeType.FULL_TIME,
                LocalDate.of(2024, 7, 1), new PayDetails(new BigDecimal("-5000"), null, null, null, null, null),
                "Monthly salary must be greater than 0 and at most 1,00,00,000.");

        // TC13: Manager with team size 0
        verifyValidationTest("TC13", "EMP013", "Ravi Kumar", "ravi@company.com", "9876543210", EmployeeType.MANAGER,
                LocalDate.of(2024, 7, 1), new PayDetails(Money.of(50000), null, null, null, null, 0),
                "Team size must be between 1 and 500.");

        // TC14: Part-Time with 400 hours
        verifyValidationTest("TC14", "EMP014", "Ravi Kumar", "ravi@company.com", "9876543210", EmployeeType.PART_TIME,
                LocalDate.of(2024, 7, 1), new PayDetails(null, Money.of(300), new BigDecimal("400"), null, null, null),
                "Hours worked must be between 0 and 300 for the month.");

        // TC15: Join date 10 days in the future
        verifyValidationTest("TC15", "EMP015", "Ravi Kumar", "ravi@company.com", "9876543210", EmployeeType.FULL_TIME,
                LocalDate.now().plusDays(10), new PayDetails(Money.of(50000), null, null, null, null, null),
                "Join date cannot be in the future.");

        // TC16: Employee code "E1"
        verifyValidationTest("TC16", "E1", "Ravi Kumar", "ravi@company.com", "9876543210", EmployeeType.FULL_TIME,
                LocalDate.of(2024, 7, 1), new PayDetails(Money.of(50000), null, null, null, null, null),
                "Employee code must be 2-4 capital letters followed by 3-6 digits (e.g. EMP001).");

        System.out.println("---- Runtime polymorphism (Listing 9.1) ----");
        List<Employee> staff = List.of(tc01, tc02, tc03, tc04, tc05);
        for (Employee e : staff) {
            System.out.printf("%-17s -> %.2f%n", e.getClass().getSimpleName(), e.calculateNetSalary());
        }

        System.out.printf("%nResult: %d/16 test cases PASSED (%d failed).%n", passedCount, failedCount);
        if (failedCount > 0) {
            throw new AssertionError(failedCount + " test cases failed!");
        }
    }

    private static void verifySalaryTest(String tc, Employee e, BigDecimal expGross, BigDecimal expDed, BigDecimal expNet) {
        BigDecimal obsGross = e.calculateGrossSalary();
        BigDecimal obsDed = e.calculateDeductions();
        BigDecimal obsNet = e.calculateNetSalary();

        System.out.printf("%s %s %s Gross=%.2f Deductions=%.2f Net=%.2f%n",
                tc, e.getEmpCode(), e.getType().name(), obsGross, obsDed, obsNet);

        if (expGross.compareTo(obsGross) == 0 && expDed.compareTo(obsDed) == 0 && expNet.compareTo(obsNet) == 0) {
            passedCount++;
        } else {
            failedCount++;
            System.err.printf("MISMATCH in %s: expected Gross=%.2f, Ded=%.2f, Net=%.2f%n", tc, expGross, expDed, expNet);
        }
    }

    private static void verifyValidationTest(String tc, String code, String name, String email, String phone,
                                            EmployeeType type, LocalDate joinDate, PayDetails pay, String expectedMsg) {
        Employee e = EmployeeFactory.create(type, 0, code, name, email, phone, "Engineering", "Developer", joinDate, pay);
        try {
            e.validate();
            failedCount++;
            System.out.println(tc + " " + code + " UNEXPECTED PASS (validation did not catch error)");
        } catch (ValidationException ex) {
            String obsMsg = ex.getErrors().get(0);
            System.out.println(tc + " " + code + " REJECTED: " + obsMsg);
            if (expectedMsg.equals(obsMsg)) {
                passedCount++;
            } else {
                failedCount++;
                System.err.printf("MISMATCH in %s message: expected '%s', got '%s'%n", tc, expectedMsg, obsMsg);
            }
        }
    }
}
