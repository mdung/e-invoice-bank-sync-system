import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import {
  Box,
  Button,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  IconButton,
} from '@mui/material'
import { Add as AddIcon, Edit as EditIcon, Delete as DeleteIcon } from '@mui/icons-material'
import { api } from '../../api/axios'

export default function Customers() {
  const [search, setSearch] = useState('')
  const [open, setOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const queryClient = useQueryClient()

  const { data: customers = [], isLoading } = useQuery({
    queryKey: ['customers', search],
    queryFn: async () => {
      const response = await api.get('/customers', { params: { search } })
      return response.data.data
    },
  })

  const createMutation = useMutation({
    mutationFn: (customer) => api.post('/customers', customer),
    onSuccess: () => {
      queryClient.invalidateQueries(['customers'])
      setOpen(false)
    },
  })

  const updateMutation = useMutation({
    mutationFn: ({ id, customer }) => api.put(`/customers/${id}`, customer),
    onSuccess: () => {
      queryClient.invalidateQueries(['customers'])
      setOpen(false)
      setEditing(null)
    },
  })

  const deleteMutation = useMutation({
    mutationFn: (id) => api.delete(`/customers/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries(['customers'])
    },
  })

  const handleSubmit = (e) => {
    e.preventDefault()
    const formData = new FormData(e.target)
    const customer = {
      name: formData.get('name'),
      taxCode: formData.get('taxCode'),
      address: formData.get('address'),
      email: formData.get('email'),
      phone: formData.get('phone'),
      currency: formData.get('currency'),
    }
    if (editing) {
      updateMutation.mutate({ id: editing.id, customer })
    } else {
      createMutation.mutate(customer)
    }
  }

  return (
    <div>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
        <h2>Customers</h2>
        <Box>
          <TextField
            size="small"
            placeholder="Search..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            sx={{ mr: 2 }}
          />
          <Button
            variant="contained"
            startIcon={<AddIcon />}
            onClick={() => {
              setEditing(null)
              setOpen(true)
            }}
          >
            Add Customer
          </Button>
        </Box>
      </Box>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Name</TableCell>
              <TableCell>Tax Code</TableCell>
              <TableCell>Email</TableCell>
              <TableCell>Phone</TableCell>
              <TableCell>Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {customers.map((customer) => (
              <TableRow key={customer.id}>
                <TableCell>{customer.name}</TableCell>
                <TableCell>{customer.taxCode}</TableCell>
                <TableCell>{customer.email}</TableCell>
                <TableCell>{customer.phone}</TableCell>
                <TableCell>
                  <IconButton
                    size="small"
                    onClick={() => {
                      setEditing(customer)
                      setOpen(true)
                    }}
                  >
                    <EditIcon />
                  </IconButton>
                  <IconButton
                    size="small"
                    onClick={() => deleteMutation.mutate(customer.id)}
                  >
                    <DeleteIcon />
                  </IconButton>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={open} onClose={() => setOpen(false)} maxWidth="sm" fullWidth>
        <form onSubmit={handleSubmit}>
          <DialogTitle>{editing ? 'Edit' : 'Add'} Customer</DialogTitle>
          <DialogContent>
            <TextField
              fullWidth
              margin="normal"
              name="name"
              label="Name"
              required
              defaultValue={editing?.name}
            />
            <TextField
              fullWidth
              margin="normal"
              name="taxCode"
              label="Tax Code"
              defaultValue={editing?.taxCode}
            />
            <TextField
              fullWidth
              margin="normal"
              name="address"
              label="Address"
              multiline
              defaultValue={editing?.address}
            />
            <TextField
              fullWidth
              margin="normal"
              name="email"
              label="Email"
              type="email"
              defaultValue={editing?.email}
            />
            <TextField
              fullWidth
              margin="normal"
              name="phone"
              label="Phone"
              defaultValue={editing?.phone}
            />
            <TextField
              fullWidth
              margin="normal"
              name="currency"
              label="Currency"
              defaultValue={editing?.currency || 'USD'}
            />
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setOpen(false)}>Cancel</Button>
            <Button type="submit" variant="contained">
              {editing ? 'Update' : 'Create'}
            </Button>
          </DialogActions>
        </form>
      </Dialog>
    </div>
  )
}

