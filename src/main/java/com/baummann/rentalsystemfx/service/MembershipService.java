package com.baummann.rentalsystemfx.service;

import com.baummann.rentalsystemfx.data.MemberRegistry;
import com.baummann.rentalsystemfx.model.Member;
import com.baummann.rentalsystemfx.service.pricing.PricePolicy;

import java.util.List;
import java.util.Optional;

// Business logic for managing members and their memberships
public class MembershipService {

    private final MemberRegistry registry;

    public MembershipService(MemberRegistry registry) {
        this.registry = registry;
    }

    // Create
    public Optional<Member> addMember(int id, String name, PricePolicy policy) {

        // Control if member exists
        Member existing = registry.findMemberById(id);
        if (existing != null) {
            System.out.println("Medlem med medlemsnummer " + id + " finns redan.");
            return Optional.empty();
        }

        Member member = new Member(id, name, policy);
        registry.addMember(member);
        System.out.println("Ny medlem tillagd: " + member);

        return Optional.of(member);
    }

    // Find member with id
    public Optional<Member> findMemberById(int id) {
        Member member = registry.findMemberById(id);
        return Optional.ofNullable(member);
    }

    // List all members
    public List<Member> listMembers() {
        return registry.getAllMembers();
    }

    // Update
    public boolean changeMemberPolicy(int memberId, PricePolicy newPolicy) {

        Member member = registry.findMemberById(memberId);

        if (member == null) {
            System.out.println("Medlem med medlemsnummer " + memberId + " hittades inte.");
            return false;
        }

        member.setPolicy(newPolicy);
        System.out.println("Medlemskap uppdaterat: " + member);
        return true;
    }

    // Delete
    public boolean removeMember(int id) {
        Member existing = registry.findMemberById(id);
        if (existing == null) {
            return false;
        }
        registry.removeMember(existing);
        return true;
    }

    public double calculateMembershipRevenue() {
        List<Member> allMembers = registry.getAllMembers();
        return allMembers.stream()
                .mapToDouble(m -> m.getPolicy().getMembershipFee())
                .sum();
    }


}