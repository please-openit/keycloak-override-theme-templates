package it.pleaseopen.overridethemetemplatepage.jpa;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(
        name = "POIT_custom_realm_attribute",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"ID"})})
@NamedQueries({@NamedQuery(name = "findByRealm", query = "from CustomRealmAttributeEntity where realmId = :realm")})
public class CustomRealmAttributeEntity implements Serializable {

    @Id
    @Column(name="ID")
    private String id;

    @Column(name="REALM_ID", length = 36, nullable = false)
    private String realmId;

    @Column(name="ATTR_KEY", length = 255)
    private String attrKey;

    @Column(name="ATTR_VALUE", length = 255)
    private String attrValue;

    public CustomRealmAttributeEntity() {
    }

    public CustomRealmAttributeEntity(String realmId, String attrKey, String attrValue) {
        this.id = UUID.randomUUID().toString();
        this.realmId = realmId;
        this.attrKey = attrKey;
        this.attrValue = attrValue;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRealmId() {
        return realmId;
    }

    public void setRealmId(String realmId) {
        this.realmId = realmId;
    }

    public String getAttrKey() {
        return attrKey;
    }

    public void setAttrKey(String attrKey) {
        this.attrKey = attrKey;
    }

    public String getAttrValue() {
        return attrValue;
    }

    public void setAttrValue(String attrValue) {
        this.attrValue = attrValue;
    }
}
