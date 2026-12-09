package com.talha.contactmanagement.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "contact_phones", schema = "dbo",
       indexes = @Index(name = "ix_contact_phones_contact_id", columnList = "contact_id"))
public class ContactPhone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contact_id", nullable = false)
    private Contact contact;

    @Column(nullable = false, length = 30)
    private String phone;

    @Column(nullable = false, length = 30)
    private String label;

    public Long getId() { return id; }
    public Contact getContact() { return contact; }
    public void setContact(Contact contact) { this.contact = contact; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
}
