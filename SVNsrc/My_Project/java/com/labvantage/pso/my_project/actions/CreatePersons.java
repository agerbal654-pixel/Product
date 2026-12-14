package com.labvantage.pso.my_project.actions;

import sapphire.SapphireException;
import sapphire.action.AddOrEditSDI;
import sapphire.action.BaseAction;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class CreatePersons extends BaseAction {
    public void processAction(PropertyList actionProps) throws SapphireException {
        try {
            Logger.logInfo("----- Creating Persons Action Start -----");

            String personid = actionProps.getProperty("personid");
            String firstName = actionProps.getProperty("firstname");
            String lastName = actionProps.getProperty("lastname");
            String dob = actionProps.getProperty("dob");
            String age = actionProps.getProperty("age");
            String sex = actionProps.getProperty("sex");
            String bloodGroup = actionProps.getProperty("bloodgroup");
            String mobileNo = actionProps.getProperty("mobileno");
            String emailId = actionProps.getProperty("emailid");
            String address = actionProps.getProperty("address");
            String country = actionProps.getProperty("country");
            String state = actionProps.getProperty("state");
            String city = actionProps.getProperty("city");

            Logger.logInfo("Person: " + firstName + " " + lastName + ", Dob: " + dob + ", Age: " + age
                    + ", Gender: " + sex + ", Blood Group: " + bloodGroup);
            Logger.logInfo("Mobile Number: " + mobileNo + ", Email ID: " + emailId);
            Logger.logInfo("Address: " + address + ", City: " + city + ", State: " + state + ", Country: " + country);

            if ((firstName == NULL || firstName.isEmpty()) || (lastName == NULL || lastName.isEmpty())
                    || (dob == NULL || dob.isEmpty()) || (age == NULL || age.isEmpty())
                    || (sex == NULL || sex.isEmpty()) || (bloodGroup == NULL || bloodGroup.isEmpty())
                    || (mobileNo == NULL || mobileNo.isEmpty()) || (emailId == NULL || emailId.isEmpty())
                    || (address == NULL || address.isEmpty()) || (country == NULL || country.isEmpty())
                    || (state == NULL || state.isEmpty()) || (city == NULL || city.isEmpty())) {
                throw new SapphireException("One or more required Person details are empty or null");
            }

            String newPersonid = createPersonInTable(personid, firstName, lastName, dob, age, sex, bloodGroup,
                    mobileNo, emailId, address, country, state, city);
            actionProps.setProperty("newkeyid1", newPersonid);

        }
        catch (SapphireException e) {
            Logger.logInfo("Required Person details are empty or null");
            throw new SapphireException(e.getMessage());
        }
        catch (Exception e) {
            Logger.logInfo("Exception occurred: " + e.getMessage());
            throw new SapphireException(e.getMessage());
        }
    }

    private String createPersonInTable(String personid, String firstName, String lastName, String dob, String age,
                                       String sex, String bloodGroup, String mobileNo, String emailId,
                                       String address, String country, String state, String city) throws SapphireException {

        PropertyList prop = new PropertyList();
        prop.setProperty(AddOrEditSDI.PROPERTY_SDCID, "Person");
        if (personid != NULL && !personid.isEmpty()) {
            prop.setProperty(AddOrEditSDI.PROPERTY_KEYID1, personid);
        }
        prop.setProperty("firstname", firstName);
        prop.setProperty("lastname", lastName);
        prop.setProperty("dob", dob);
        prop.setProperty("age", age);
        prop.setProperty("sex", sex);
        prop.setProperty("bloodgroup", bloodGroup);
        prop.setProperty("mobileno", mobileNo);
        prop.setProperty("emailid", emailId);
        prop.setProperty("address", address);
        prop.setProperty("country", country);
        prop.setProperty("state", state);
        prop.setProperty("city", city);
        getActionProcessor().processAction(AddOrEditSDI.ID, AddOrEditSDI.VERSIONID, prop);

        String newPersonid = prop.getProperty("newkeyid1");
        Logger.logInfo("Person created/updated successfully: " + newPersonid);
        return newPersonid;
    }

}
