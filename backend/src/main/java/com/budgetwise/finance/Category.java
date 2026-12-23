package com.budgetwise.finance;
import com.budgetwise.entity.User;
import jakarta.persistence.*;
@Entity
@Table(name="categories",uniqueConstraints=@UniqueConstraint(name="uq_category_owner_name",columnNames={"user_id","name"}))
public class Category {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) User owner;
 @Column(nullable=false,length=60) String name;
 @Column(name="default_category",nullable=false) boolean defaultCategory;
 public Long getId(){return id;}
 public String getName(){return name;}
 protected Category() {}
 Category(User owner,String name,boolean standard){this.owner=owner;this.name=name;this.defaultCategory=standard;}
}
