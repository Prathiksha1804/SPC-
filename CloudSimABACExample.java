package org.cloudbus.cloudsim.examples;

import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.*;

import java.util.*;

class User {
    String name;
    String role;
    String department;

    User(String name, String role, String department) {
        this.name = name;
        this.role = role;
        this.department = department;
    }
}

class ABACPolicy {
    public static boolean isAllowed(User user, Vm vm, String action) {

        if (user.role.equalsIgnoreCase("admin")) {
            return true;
        }

        if (vm.getMips() > 1000 && !user.department.equalsIgnoreCase("IT")) {
            return false;
        }

        if (user.role.equalsIgnoreCase("employee") && action.equalsIgnoreCase("write")) {
            return false;
        }

        return true;
    }
}

public class CloudSimABACExample {

    public static void main(String[] args) {

        try {
            int numUser = 1;
            Calendar calendar = Calendar.getInstance();
            boolean traceFlag = false;

            CloudSim.init(numUser, calendar, traceFlag);

            Datacenter datacenter = createDatacenter("Datacenter_0");

            DatacenterBroker broker = new DatacenterBroker("Broker");
            int brokerId = broker.getId();

            List<Vm> vmList = new ArrayList<>();

            Vm vm1 = new Vm(0, brokerId, 500, 1, 512, 1000, 1000,
                    "Xen", new CloudletSchedulerTimeShared());

            Vm vm2 = new Vm(1, brokerId, 1500, 1, 512, 1000, 1000,
                    "Xen", new CloudletSchedulerTimeShared());

            vmList.add(vm1);
            vmList.add(vm2);

            broker.submitVmList(vmList);

            User admin = new User("Alice", "admin", "HR");
            User employee = new User("Bob", "employee", "Finance");
            User itStaff = new User("Charlie", "employee", "IT");

            checkAccess(admin, vm2, "write");
            checkAccess(employee, vm2, "read");
            checkAccess(employee, vm1, "write");
            checkAccess(itStaff, vm2, "read");

            CloudSim.startSimulation();
            CloudSim.stopSimulation();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Datacenter createDatacenter(String name) throws Exception {

        List<Host> hostList = new ArrayList<>();
        List<Pe> peList = new ArrayList<>();

        peList.add(new Pe(0, new PeProvisionerSimple(1000)));

        int ram = 2048;
        long storage = 1000000;
        int bw = 10000;

        hostList.add(new Host(
                0,
                new RamProvisionerSimple(ram),
                new BwProvisionerSimple(bw),
                storage,
                peList,
                new VmSchedulerTimeShared(peList)
        ));

        DatacenterCharacteristics characteristics =
                new DatacenterCharacteristics(
                        "x86", "Linux", "Xen",
                        hostList, 10.0, 3.0, 0.05, 0.1, 0.1
                );

        return new Datacenter(name, characteristics,
                new VmAllocationPolicySimple(hostList),
                new LinkedList<>(), 0);
    }

    private static void checkAccess(User user, Vm vm, String action) {
        boolean allowed = ABACPolicy.isAllowed(user, vm, action);

        System.out.println("User: " + user.name +
                " | Role: " + user.role +
                " | Dept: " + user.department +
                " | VM MIPS: " + vm.getMips() +
                " | Action: " + action +
                " => " + (allowed ? "ACCESS GRANTED" : "ACCESS DENIED"));
    }
}